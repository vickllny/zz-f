package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReminderType implements CodeEnum<String> {

    APP("app"),
    SMS("sms"),
    EMAIL("email"),
    WECHAT("wechat");

    private final String code;
}
