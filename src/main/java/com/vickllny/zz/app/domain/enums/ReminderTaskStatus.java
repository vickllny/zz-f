package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReminderTaskStatus implements CodeEnum<String> {

    PENDING("pending"),
    SENT("sent"),
    FAILED("failed"),
    CANCELLED("cancelled");

    private final String code;
}
