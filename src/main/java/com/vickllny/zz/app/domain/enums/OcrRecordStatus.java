package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OcrRecordStatus implements CodeEnum<String> {

    PROCESSING("processing"),
    SUCCESS("success"),
    FAILED("failed");

    private final String code;
}
