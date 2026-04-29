package com.vickllny.zz.app.service;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Refresh Token 结果。
 */
@Data
@AllArgsConstructor
public class RefreshTokenBundle {

    private String refreshToken;
    private Long expiresIn;
}
