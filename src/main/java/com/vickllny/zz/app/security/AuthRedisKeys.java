package com.vickllny.zz.app.security;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 认证模块 Redis Key 统一管理。
 */
public final class AuthRedisKeys {

    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter MINUTE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    private AuthRedisKeys() {
    }

    public static String smsCooldown(String phone) {
        return "auth:sms:cooldown:" + phone;
    }

    public static String smsDaily(String phone, LocalDateTime now) {
        return "auth:sms:daily:" + phone + ":" + DAY_FORMATTER.format(now);
    }

    public static String smsIp(String ip, LocalDateTime now) {
        return "auth:sms:ip:" + ip + ":" + MINUTE_FORMATTER.format(now);
    }

    public static String smsDevice(String deviceId, LocalDateTime now) {
        return "auth:sms:device:" + deviceId + ":" + DAY_FORMATTER.format(now);
    }

    public static String captcha(String captchaId) {
        return "auth:captcha:" + captchaId;
    }

    public static String blackPhone(String phone) {
        return "auth:black:phone:" + phone;
    }

    public static String blackIp(String ip) {
        return "auth:black:ip:" + ip;
    }

    public static String blackDevice(String deviceId) {
        return "auth:black:device:" + deviceId;
    }

    public static String smsCode(String phone) {
        return "auth:sms:code:" + phone;
    }

    public static String smsCodeFail(String phone) {
        return "auth:sms:code:fail:" + phone;
    }

    public static String loginFail(String phone) {
        return "auth:login:fail:" + phone;
    }

    public static String loginLock(String phone) {
        return "auth:login:lock:" + phone;
    }

    public static String loginIp(String ip, LocalDateTime now) {
        return "auth:login:ip:" + ip + ":" + MINUTE_FORMATTER.format(now);
    }

    public static String loginDevice(String deviceId, LocalDateTime now) {
        return "auth:login:device:" + deviceId + ":" + MINUTE_FORMATTER.format(now);
    }

    public static String refresh(String refreshTokenHash) {
        return "auth:refresh:" + refreshTokenHash;
    }

    public static String refreshIp(String ip, LocalDateTime now) {
        return "auth:refresh:ip:" + ip + ":" + MINUTE_FORMATTER.format(now);
    }

    public static String refreshDevice(String deviceId, LocalDateTime now) {
        return "auth:refresh:device:" + deviceId + ":" + MINUTE_FORMATTER.format(now);
    }
}
