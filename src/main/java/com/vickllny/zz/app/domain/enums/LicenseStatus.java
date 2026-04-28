package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LicenseStatus implements CodeEnum<String> {

    NORMAL("normal"),
    EXPIRING("expiring"),
    EXPIRED("expired");

    private final String code;
}
