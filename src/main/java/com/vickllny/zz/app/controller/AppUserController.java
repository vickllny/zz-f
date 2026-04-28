package com.vickllny.zz.app.controller;

import com.vickllny.zz.app.dto.user.AppUserProfileResponse;
import com.vickllny.zz.app.service.AppUserService;
import com.vickllny.zz.dto.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * App 用户接口。
 */
@RestController
@RequestMapping("/app/api/v1/user")
@RequiredArgsConstructor
public class AppUserController {

    private final AppUserService appUserService;

    @GetMapping("/me")
    public Result<AppUserProfileResponse> me() {
        return Result.ok(appUserService.getCurrentUserProfile());
    }
}
