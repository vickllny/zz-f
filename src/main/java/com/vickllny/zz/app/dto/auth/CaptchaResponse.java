package com.vickllny.zz.app.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 图形验证码响应。
 */
@Data
@AllArgsConstructor
public class CaptchaResponse {

    private String captchaId;
    private String imageBase64;
}
