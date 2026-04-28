package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SmsScene implements CodeEnum<String> {

    LOGIN("login"),
    REMINDER("reminder");

    private final String code;
}
