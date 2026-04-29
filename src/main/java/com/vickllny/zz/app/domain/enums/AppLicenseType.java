package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

/**
 * App 端证照类型枚举，code 对应 licenseTypeId。
 */
@Getter
@RequiredArgsConstructor
public enum AppLicenseType implements CodeEnum<Long> {

    BUSINESS_LICENSE(1L, "营业执照"),
    FOOD_BUSINESS_LICENSE(2L, "食品经营许可证"),
    HEALTH_CERTIFICATE(3L, "健康证"),
    LEASE_CONTRACT(4L, "租赁合同"),
    INSURANCE(5L, "保险"),
    ID_CARD(6L, "身份证"),
    OTHER(7L, "其他");

    private final Long code;
    private final String label;

    public static AppLicenseType ofText(final String text) {
        if(StringUtils.isBlank(text)){
            return OTHER;
        }
        for (final AppLicenseType licenseType : Arrays.stream(AppLicenseType.values()).filter(a -> a.getCode() != 7L).toList()) {
            if (text.equals(licenseType.getLabel())) {
                return licenseType;
            }
        }
        return OTHER;
    }
}
