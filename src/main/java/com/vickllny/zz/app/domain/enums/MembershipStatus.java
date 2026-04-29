package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MembershipStatus implements CodeEnum<String> {

    ACTIVE("active"),
    EXPIRED("expired"),
    CANCELLED("cancelled");

    private final String code;
}
