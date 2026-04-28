package com.vickllny.zz.app.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 限流结果。
 */
@Data
@AllArgsConstructor
public class RateLimitResult {

    private long currentCount;
    private long remainingCount;
    private long expireSeconds;
}
