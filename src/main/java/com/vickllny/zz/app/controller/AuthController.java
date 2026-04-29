package com.vickllny.zz.app.controller;

import com.vickllny.zz.app.dto.auth.CaptchaResponse;
import com.vickllny.zz.app.dto.auth.LoginSmsRequest;
import com.vickllny.zz.app.dto.auth.LoginSmsResponse;
import com.vickllny.zz.app.dto.auth.RefreshTokenRequest;
import com.vickllny.zz.app.dto.auth.RefreshTokenResponse;
import com.vickllny.zz.app.dto.auth.SendSmsCodeRequest;
import com.vickllny.zz.app.service.AuthService;
import com.vickllny.zz.dto.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证相关接口。
 */
@RestController
@RequestMapping("/app/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/captcha")
    public Result<CaptchaResponse> captcha() {
        return Result.ok(authService.createCaptcha());
    }

    @PostMapping("/sms/send")
    public Result<Void> sendSmsCode(@Valid @RequestBody SendSmsCodeRequest request) {
        authService.sendSmsCode(request);
        return Result.ok();
    }

    @PostMapping("/login/sms")
    public Result<LoginSmsResponse> loginBySms(@Valid @RequestBody LoginSmsRequest request) {
        return Result.ok(authService.loginBySms(request));
    }

    @PostMapping("/token/refresh")
    public Result<RefreshTokenResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return Result.ok(authService.refreshToken(request));
    }
}
