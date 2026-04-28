package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PayChannel implements CodeEnum<String> {

    WECHAT("wechat"),
    ALIPAY("alipay"),
    APPLE("apple");

    private final String code;
}
