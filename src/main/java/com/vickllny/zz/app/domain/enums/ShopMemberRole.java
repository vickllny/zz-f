package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ShopMemberRole implements CodeEnum<String> {

    OWNER("owner"),
    ADMIN("admin"),
    MEMBER("member");

    private final String code;
}
