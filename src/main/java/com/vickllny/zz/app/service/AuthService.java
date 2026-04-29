package com.vickllny.zz.app.service;

import com.vickllny.zz.app.domain.AppUser;
import com.vickllny.zz.app.dto.auth.CaptchaResponse;
import com.vickllny.zz.app.dto.auth.LoginSmsRequest;
import com.vickllny.zz.app.dto.auth.LoginSmsResponse;
import com.vickllny.zz.app.dto.auth.RefreshTokenRequest;
import com.vickllny.zz.app.dto.auth.RefreshTokenResponse;
import com.vickllny.zz.app.dto.auth.SendSmsCodeRequest;
import com.vickllny.zz.app.security.ClientInfo;
import com.vickllny.zz.app.security.JwtUtil;
import com.vickllny.zz.app.security.MaskingUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 认证服务。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService implements RefreshTokenService.JwtIssuer {

    private final JwtUtil jwtUtil;
    private final AppUserService appUserService;
    private final AuthRiskService authRiskService;
    private final CaptchaService captchaService;
    private final SmsCodeService smsCodeService;
    private final RefreshTokenService refreshTokenService;

    public CaptchaResponse createCaptcha() {
        return captchaService.createCaptcha();
    }

    public void sendSmsCode(SendSmsCodeRequest request) {
        ClientInfo clientInfo = authRiskService.currentClient(request.getDeviceId(), request.getPlatform());
        authRiskService.checkPhoneFormat(request.getPhone());
        authRiskService.assertNotBlacklisted(request.getPhone(), clientInfo);
        captchaService.verifyCaptcha(request.getCaptchaId(), request.getCaptchaCode());
        authRiskService.applySmsSendRisk(request.getPhone(), clientInfo);

        smsCodeService.createAndStore(request.getPhone());
        authRiskService.markSmsCooldown(request.getPhone());
        log.info("simulate send sms code, phone={}, ip={}, device={}",
            MaskingUtil.maskPhone(request.getPhone()), clientInfo.getIp(), clientInfo.getDeviceId());
    }

    public LoginSmsResponse loginBySms(LoginSmsRequest request) {
        ClientInfo clientInfo = authRiskService.currentClient(request.getDeviceId(), request.getPlatform());
        authRiskService.checkPhoneFormat(request.getPhone());
        authRiskService.assertNotBlacklisted(request.getPhone(), clientInfo);
        authRiskService.assertLoginNotLocked(request.getPhone());
        authRiskService.applyLoginRisk(clientInfo);

        try {
            smsCodeService.verifyOrThrow(request.getPhone(), request.getCode());
        } catch (RuntimeException exception) {
            authRiskService.recordLoginFailure(request.getPhone());
            throw exception;
        }

        authRiskService.clearLoginFailure(request.getPhone());
        AppUser user = appUserService.findActiveByPhone(request.getPhone());
        if (user == null) {
            user = appUserService.createUser(request.getPhone());
        }
        appUserService.updateLastLoginTime(user.getId());

        String token = generateAccessToken(user.getId(), user.getPhone());
        RefreshTokenBundle refreshTokenBundle = refreshTokenService.createToken(user, clientInfo);
        return LoginSmsResponse.builder()
            .token(token)
            .expiresIn(jwtUtil.getExpireSeconds())
            .refreshToken(refreshTokenBundle.getRefreshToken())
            .refreshExpiresIn(refreshTokenBundle.getExpiresIn())
            .user(appUserService.toProfile(user))
            .build();
    }

    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        ClientInfo clientInfo = authRiskService.currentClient(request.getDeviceId(), request.getPlatform());
        authRiskService.assertNotBlacklisted("", clientInfo);
        authRiskService.applyRefreshRisk(clientInfo);
        return refreshTokenService.refresh(request.getRefreshToken(), clientInfo, this);
    }

    @Override
    public String generateAccessToken(Long userId, String phone) {
        return jwtUtil.generateToken(userId, phone);
    }

    @Override
    public long getAccessExpireSeconds() {
        return jwtUtil.getExpireSeconds();
    }
}
