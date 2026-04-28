package com.vickllny.zz.app.service;

import com.vickllny.zz.app.exception.BizException;
import com.vickllny.zz.app.exception.ErrorCode;
import com.vickllny.zz.app.properties.SecurityProperties;
import com.vickllny.zz.app.security.AuthRedisKeys;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 短信验证码服务。
 */
@Service
@RequiredArgsConstructor
public class SmsCodeService {

    private static final String FIXED_SMS_CODE = "123456";

    private final AuthRedisService authRedisService;
    private final SecurityProperties securityProperties;

    public String createAndStore(String phone) {
        authRedisService.setValue(
            AuthRedisKeys.smsCode(phone),
            FIXED_SMS_CODE,
            Duration.ofSeconds(securityProperties.getSms().getCodeExpireSeconds())
        );
        authRedisService.delete(AuthRedisKeys.smsCodeFail(phone));
        return FIXED_SMS_CODE;
    }

    public void verifyOrThrow(String phone, String code) {
        String storedCode = authRedisService.getValue(AuthRedisKeys.smsCode(phone))
            .orElseThrow(() -> new BizException(ErrorCode.SMS_CODE_EXPIRED));
        if (!storedCode.equals(code)) {
            long failCount = authRedisService.incrementWithExpire(
                AuthRedisKeys.smsCodeFail(phone),
                Duration.ofSeconds(securityProperties.getSms().getCodeExpireSeconds())
            );
            if (failCount >= securityProperties.getSms().getCodeMaxFailCount()) {
                authRedisService.delete(AuthRedisKeys.smsCode(phone));
                authRedisService.delete(AuthRedisKeys.smsCodeFail(phone));
            }
            throw new BizException(ErrorCode.SMS_CODE_INVALID);
        }
        authRedisService.delete(AuthRedisKeys.smsCode(phone));
        authRedisService.delete(AuthRedisKeys.smsCodeFail(phone));
    }
}
