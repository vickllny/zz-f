package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EnableStatus implements CodeEnum<Integer> {

    DISABLED(0),
    ENABLED(1);

    private final Integer code;
}
