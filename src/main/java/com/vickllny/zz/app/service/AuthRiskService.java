package com.vickllny.zz.app.service;

import com.vickllny.zz.exception.BizException;
import com.vickllny.zz.exception.ErrorCode;
import com.vickllny.zz.app.properties.SecurityProperties;
import com.vickllny.zz.app.security.AuthRedisKeys;
import com.vickllny.zz.app.security.ClientInfo;
import com.vickllny.zz.app.security.ClientInfoHolder;
import com.vickllny.zz.app.security.RedisRateLimiter;
import java.time.Duration;
import java.time.LocalDateTime;

import com.vickllny.zz.exception.TooManyRequestsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 认证风控服务。
 */
@Service
@RequiredArgsConstructor
public class AuthRiskService {

    private final AuthRedisService authRedisService;
    private final RedisRateLimiter redisRateLimiter;
    private final SecurityProperties securityProperties;

    public ClientInfo currentClient(String deviceId, String platform) {
        return ClientInfoHolder.merge(deviceId, platform);
    }

    public void checkPhoneFormat(String phone) {
        if (phone == null || !phone.matches("^1\\d{10}$")) {
            throw new BizException(ErrorCode.INVALID_PHONE);
        }
    }

    public void assertNotBlacklisted(String phone, ClientInfo clientInfo) {
        boolean phoneBlocked = phone != null && !phone.isBlank() && authRedisService.hasKey(AuthRedisKeys.blackPhone(phone));
        boolean ipBlocked = clientInfo.getIp() != null && !clientInfo.getIp().isBlank()
            && authRedisService.hasKey(AuthRedisKeys.blackIp(clientInfo.getIp()));
        boolean deviceBlocked = clientInfo.getDeviceId() != null && !clientInfo.getDeviceId().isBlank()
            && authRedisService.hasKey(AuthRedisKeys.blackDevice(clientInfo.getDeviceId()));
        if (phoneBlocked || ipBlocked || deviceBlocked) {
            throw new BizException(ErrorCode.BLACKLISTED);
        }
    }

    public void applySmsSendRisk(String phone, ClientInfo clientInfo) {
        LocalDateTime now = LocalDateTime.now();
        if (authRedisService.hasKey(AuthRedisKeys.smsCooldown(phone))) {
            long retryAfter = authRedisService.getExpireSeconds(AuthRedisKeys.smsCooldown(phone)).orElse(60L);
            throw new TooManyRequestsException(retryAfter);
        }

        redisRateLimiter.check(AuthRedisKeys.smsDaily(phone, now), secondsUntilEndOfDay(now),
            securityProperties.getSms().getDailyLimitPerPhone());
        redisRateLimiter.check(AuthRedisKeys.smsIp(clientInfo.getIp(), now), 60,
            securityProperties.getSms().getIpMinuteLimit());
        redisRateLimiter.check(AuthRedisKeys.smsDevice(clientInfo.getDeviceId(), now), secondsUntilEndOfDay(now),
            securityProperties.getSms().getDailyLimitPerDevice());
    }

    public void markSmsCooldown(String phone) {
        authRedisService.setValue(
            AuthRedisKeys.smsCooldown(phone),
            "1",
            Duration.ofSeconds(securityProperties.getSms().getCooldownSeconds())
        );
    }

    public void assertLoginNotLocked(String phone) {
        if (authRedisService.hasKey(AuthRedisKeys.loginLock(phone))) {
            throw new BizException(ErrorCode.LOGIN_LOCKED);
        }
    }

    public void applyLoginRisk(ClientInfo clientInfo) {
        LocalDateTime now = LocalDateTime.now();
        redisRateLimiter.check(AuthRedisKeys.loginIp(clientInfo.getIp(), now), 60,
            securityProperties.getLogin().getIpMinuteLimit());
        redisRateLimiter.check(AuthRedisKeys.loginDevice(clientInfo.getDeviceId(), now), 60,
            securityProperties.getLogin().getDeviceMinuteLimit());
    }

    public void recordLoginFailure(String phone) {
        long failCount = authRedisService.incrementWithExpire(
            AuthRedisKeys.loginFail(phone),
            Duration.ofMinutes(securityProperties.getLogin().getLockMinutes())
        );
        if (failCount >= securityProperties.getLogin().getFailLockThreshold()) {
            authRedisService.setValue(
                AuthRedisKeys.loginLock(phone),
                "1",
                Duration.ofMinutes(securityProperties.getLogin().getLockMinutes())
            );
            authRedisService.delete(AuthRedisKeys.loginFail(phone));
            throw new BizException(ErrorCode.LOGIN_LOCKED);
        }
    }

    public void clearLoginFailure(String phone) {
        authRedisService.delete(AuthRedisKeys.loginFail(phone));
        authRedisService.delete(AuthRedisKeys.loginLock(phone));
    }

    public void applyRefreshRisk(ClientInfo clientInfo) {
        LocalDateTime now = LocalDateTime.now();
        redisRateLimiter.check(AuthRedisKeys.refreshIp(clientInfo.getIp(), now), 60,
            securityProperties.getRefresh().getIpMinuteLimit());
        redisRateLimiter.check(AuthRedisKeys.refreshDevice(clientInfo.getDeviceId(), now), 60,
            securityProperties.getRefresh().getDeviceMinuteLimit());
    }

    private long secondsUntilEndOfDay(LocalDateTime now) {
        return Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay()).getSeconds();
    }
}
