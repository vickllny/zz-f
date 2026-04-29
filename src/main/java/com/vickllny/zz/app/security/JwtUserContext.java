package com.vickllny.zz.app.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前登录用户上下文。
 */
@Data
@AllArgsConstructor
public class JwtUserContext {

    private Long userId;
    private String phone;
}
