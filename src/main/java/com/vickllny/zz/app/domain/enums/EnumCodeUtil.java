package com.vickllny.zz.app.domain.enums;

import java.util.Objects;

public final class EnumCodeUtil {

    private EnumCodeUtil() {
    }

    public static <T, E extends Enum<E> & CodeEnum<T>> E fromCode(Class<E> enumType, T code) {
        for (E enumConstant : enumType.getEnumConstants()) {
            if (Objects.equals(enumConstant.getCode(), code)) {
                return enumConstant;
            }
        }
        throw new IllegalArgumentException("Unsupported code " + code + " for enum " + enumType.getSimpleName());
    }
}
