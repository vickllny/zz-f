package com.vickllny.zz.app.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * JWT 载荷信息。
 */
@Data
@AllArgsConstructor
public class JwtPayload {

    private Long userId;
    private String phone;
}
