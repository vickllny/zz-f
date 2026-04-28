package com.vickllny.zz.app.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vickllny.zz.app.exception.ErrorCode;
import com.vickllny.zz.app.exception.BizException;
import com.vickllny.zz.app.security.CaptchaRedisValue;
import com.vickllny.zz.app.security.RefreshTokenRedisValue;
import java.time.Duration;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

/**
 * 认证模块 Redis 访问封装。
 */
@Service
@RequiredArgsConstructor
public class AuthRedisService {

    private static final DefaultRedisScript<Long> INCR_WITH_EXPIRE_SCRIPT = new DefaultRedisScript<>(
        "local current = redis.call('INCR', KEYS[1]) "
            + "if current == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]) end "
            + "return current",
        Long.class
    );

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public void setValue(String key, String value, Duration duration) {
        stringRedisTemplate.opsForValue().set(key, value, duration);
    }

    public Optional<String> getValue(String key) {
        return Optional.ofNullable(stringRedisTemplate.opsForValue().get(key));
    }

    public void delete(String key) {
        stringRedisTemplate.delete(key);
    }

    public boolean hasKey(String key) {
        Boolean result = stringRedisTemplate.hasKey(key);
        return Boolean.TRUE.equals(result);
    }

    public long increment(String key) {
        Long value = stringRedisTemplate.opsForValue().increment(key);
        return value == null ? 0L : value;
    }

    public long incrementWithExpire(String key, Duration duration) {
        Long value = stringRedisTemplate.execute(
            INCR_WITH_EXPIRE_SCRIPT,
            java.util.List.of(key),
            String.valueOf(duration.getSeconds())
        );
        return value == null ? 0L : value;
    }

    public Optional<Long> getExpireSeconds(String key) {
        return Optional.ofNullable(stringRedisTemplate.getExpire(key));
    }

    public void setCaptcha(String key, CaptchaRedisValue value, Duration duration) {
        setValue(key, writeValue(value), duration);
    }

    public Optional<CaptchaRedisValue> getCaptcha(String key) {
        return getValue(key).map(value -> readValue(value, CaptchaRedisValue.class));
    }

    public void setRefreshToken(String key, RefreshTokenRedisValue value, Duration duration) {
        setValue(key, writeValue(value), duration);
    }

    public Optional<RefreshTokenRedisValue> getRefreshToken(String key) {
        return getValue(key).map(value -> readValue(value, RefreshTokenRedisValue.class));
    }

    private String writeValue(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCode.INTERNAL_ERROR);
        }
    }

    private <T> T readValue(String value, Class<T> clazz) {
        try {
            return objectMapper.readValue(value, clazz);
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCode.INTERNAL_ERROR);
        }
    }
}
