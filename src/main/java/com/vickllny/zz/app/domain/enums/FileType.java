package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FileType implements CodeEnum<String> {

    IMAGE("image"),
    PDF("pdf"),
    OTHER("other");

    private final String code;
}
