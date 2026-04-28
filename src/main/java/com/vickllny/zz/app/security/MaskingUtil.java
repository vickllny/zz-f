package com.vickllny.zz.app.security;

/**
 * 脱敏工具类。
 */
public final class MaskingUtil {

    private MaskingUtil() {
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return "****";
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
