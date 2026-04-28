package com.vickllny.zz.app.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 刷新 token 请求。
 */
@Data
public class RefreshTokenRequest {

    @NotBlank(message = "refreshToken不能为空")
    private String refreshToken;

    @NotBlank(message = "deviceId不能为空")
    private String deviceId;

    @NotBlank(message = "platform不能为空")
    private String platform;
}
