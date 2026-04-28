package com.vickllny.zz.app.service;

import com.vickllny.zz.app.domain.AppUser;
import com.vickllny.zz.app.dto.auth.RefreshTokenResponse;
import com.vickllny.zz.app.exception.BizException;
import com.vickllny.zz.app.exception.ErrorCode;
import com.vickllny.zz.app.properties.SecurityProperties;
import com.vickllny.zz.app.security.AuthRedisKeys;
import com.vickllny.zz.app.security.ClientInfo;
import com.vickllny.zz.app.security.RefreshTokenRedisValue;
import com.vickllny.zz.app.security.RefreshTokenStatus;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Refresh Token 服务。
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final AuthRedisService authRedisService;
    private final SecurityProperties securityProperties;

    public RefreshTokenBundle createToken(AppUser user, ClientInfo clientInfo) {
        String refreshToken = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireAt = now.plusSeconds(securityProperties.getRefresh().getExpireSeconds());
        authRedisService.setRefreshToken(
            AuthRedisKeys.refresh(hash(refreshToken)),
            RefreshTokenRedisValue.builder()
                .userId(user.getId())
                .phone(user.getPhone())
                .deviceId(clientInfo.getDeviceId())
                .platform(clientInfo.getPlatform())
                .status(RefreshTokenStatus.ACTIVE)
                .lastUsedTime(now.toString())
                .expireAt(expireAt.toString())
                .build(),
            Duration.ofSeconds(securityProperties.getRefresh().getExpireSeconds())
        );
        return new RefreshTokenBundle(refreshToken, securityProperties.getRefresh().getExpireSeconds());
    }

    public RefreshTokenResponse refresh(String refreshToken, ClientInfo clientInfo, JwtIssuer jwtIssuer) {
        String key = AuthRedisKeys.refresh(hash(refreshToken));
        RefreshTokenRedisValue tokenValue = authRedisService.getRefreshToken(key)
            .orElseThrow(() -> new BizException(ErrorCode.UNAUTHORIZED));
        if (tokenValue.getStatus() != RefreshTokenStatus.ACTIVE) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        if (tokenValue.getDeviceId() != null && !tokenValue.getDeviceId().isBlank()
            && !tokenValue.getDeviceId().equals(clientInfo.getDeviceId())) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        String accessToken = jwtIssuer.generateAccessToken(tokenValue.getUserId(), tokenValue.getPhone());
        RefreshTokenBundle nextToken = securityProperties.getRefresh().isRotationEnabled()
            ? rotateRefreshToken(refreshToken, tokenValue, clientInfo)
            : touchRefreshToken(refreshToken, tokenValue);
        return RefreshTokenResponse.builder()
            .token(accessToken)
            .expiresIn(jwtIssuer.getAccessExpireSeconds())
            .refreshToken(nextToken.getRefreshToken())
            .refreshExpiresIn(nextToken.getExpiresIn())
            .build();
    }

    private RefreshTokenBundle touchRefreshToken(String refreshToken, RefreshTokenRedisValue tokenValue) {
        String key = AuthRedisKeys.refresh(hash(refreshToken));
        long ttl = authRedisService.getExpireSeconds(key).orElse(securityProperties.getRefresh().getExpireSeconds());
        tokenValue.setLastUsedTime(LocalDateTime.now().toString());
        authRedisService.setRefreshToken(key, tokenValue, Duration.ofSeconds(Math.max(ttl, 1)));
        return new RefreshTokenBundle(refreshToken, ttl);
    }

    private RefreshTokenBundle rotateRefreshToken(String oldRefreshToken, RefreshTokenRedisValue oldValue, ClientInfo clientInfo) {
        String oldKey = AuthRedisKeys.refresh(hash(oldRefreshToken));
        long ttl = authRedisService.getExpireSeconds(oldKey).orElse(securityProperties.getRefresh().getExpireSeconds());
        oldValue.setStatus(RefreshTokenStatus.ROTATED);
        oldValue.setLastUsedTime(LocalDateTime.now().toString());
        authRedisService.setRefreshToken(oldKey, oldValue, Duration.ofSeconds(Math.max(ttl, 1)));

        String newRefreshToken = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireAt = now.plusSeconds(securityProperties.getRefresh().getExpireSeconds());
        authRedisService.setRefreshToken(
            AuthRedisKeys.refresh(hash(newRefreshToken)),
            RefreshTokenRedisValue.builder()
                .userId(oldValue.getUserId())
                .phone(oldValue.getPhone())
                .deviceId(clientInfo.getDeviceId())
                .platform(clientInfo.getPlatform())
                .status(RefreshTokenStatus.ACTIVE)
                .lastUsedTime(now.toString())
                .expireAt(expireAt.toString())
                .build(),
            Duration.ofSeconds(securityProperties.getRefresh().getExpireSeconds())
        );
        return new RefreshTokenBundle(newRefreshToken, securityProperties.getRefresh().getExpireSeconds());
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new BizException(ErrorCode.INTERNAL_ERROR);
        }
    }

    /**
     * access token 发放抽象。
     */
    public interface JwtIssuer {
        String generateAccessToken(Long userId, String phone);

        long getAccessExpireSeconds();
    }
}
