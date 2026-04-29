package com.vickllny.zz.app.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Refresh Token Redis 存储值。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRedisValue {

    private Long userId;
    private String phone;
    private String deviceId;
    private String platform;
    private RefreshTokenStatus status;
    private String lastUsedTime;
    private String expireAt;
}
