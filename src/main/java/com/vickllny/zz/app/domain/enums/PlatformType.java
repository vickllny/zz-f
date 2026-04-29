package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PlatformType implements CodeEnum<String> {

    IOS("ios"),
    ANDROID("android");

    private final String code;
}
