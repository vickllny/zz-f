package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RiskLevel implements CodeEnum<String> {

    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    private final String code;
}
