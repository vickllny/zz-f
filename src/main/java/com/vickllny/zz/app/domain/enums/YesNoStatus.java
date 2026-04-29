package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum YesNoStatus implements CodeEnum<Integer> {

    NO(0),
    YES(1);

    private final Integer code;
}
