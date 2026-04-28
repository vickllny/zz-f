package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SmsStatus implements CodeEnum<String> {

    PENDING("pending"),
    SENT("sent"),
    FAILED("failed");

    private final String code;
}
