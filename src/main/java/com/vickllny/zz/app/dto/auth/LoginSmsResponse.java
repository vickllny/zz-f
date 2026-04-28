package com.vickllny.zz.app.dto.auth;

import com.vickllny.zz.app.dto.user.AppUserProfileResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 短信验证码登录响应。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginSmsResponse {

    private String token;
    private Long expiresIn;
    private String refreshToken;
    private Long refreshExpiresIn;
    private AppUserProfileResponse user;
}
