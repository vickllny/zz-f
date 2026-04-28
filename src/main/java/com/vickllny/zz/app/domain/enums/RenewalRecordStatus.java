package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RenewalRecordStatus implements CodeEnum<String> {

    PROCESSING("processing"),
    COMPLETED("completed"),
    CANCELLED("cancelled");

    private final String code;
}
