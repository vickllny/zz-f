package com.vickllny.zz.app.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图形验证码 Redis 存储值。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaptchaRedisValue {

    private String code;
    private int failCount;
    private String expireAt;
}
