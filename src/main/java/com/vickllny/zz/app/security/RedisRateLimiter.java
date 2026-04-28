package com.vickllny.zz.app.security;

import com.vickllny.zz.app.exception.TooManyRequestsException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

/**
 * 基于 Redis 固定窗口计数的限流器。
 */
@Component
@RequiredArgsConstructor
public class RedisRateLimiter {

    private static final DefaultRedisScript<List> INCR_WITH_EXPIRE_SCRIPT = new DefaultRedisScript<>(
        "local current = redis.call('INCR', KEYS[1]) "
            + "if current == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]) end "
            + "local ttl = redis.call('TTL', KEYS[1]) "
            + "return {current, ttl}",
        List.class
    );

    private final StringRedisTemplate stringRedisTemplate;

    public RateLimitResult check(String key, long windowSeconds, long maxRequests) {
        List<?> values = stringRedisTemplate.execute(INCR_WITH_EXPIRE_SCRIPT, List.of(key), String.valueOf(windowSeconds));
        long current = values == null || values.isEmpty() ? 0L : Long.parseLong(values.get(0).toString());
        long ttl = values == null || values.size() < 2 ? windowSeconds : Long.parseLong(values.get(1).toString());
        long expireSeconds = ttl > 0 ? ttl : windowSeconds;
        if (current > maxRequests) {
            throw new TooManyRequestsException(expireSeconds);
        }
        return new RateLimitResult(current, Math.max(maxRequests - current, 0), expireSeconds);
    }
}
