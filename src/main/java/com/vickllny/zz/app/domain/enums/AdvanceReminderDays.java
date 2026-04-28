package com.vickllny.zz.app.domain.enums;

import com.vickllny.zz.dto.KV;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public enum AdvanceReminderDays implements CodeEnum<Integer>{

    DAYS_OF_3(3, "3天"),
    DAYS_OF_7(7, "7天"),
    DAYS_OF_30(30, "30天"),
    DAYS_OF_90(90, "90天"),
    DAYS_OF_180(180, "180天"),
    ;


    private final Integer code;
    private final String label;

    AdvanceReminderDays(final Integer code, final String label) {
        this.code = code;
        this.label = label;
    }

    public static List<KV<Integer, String>> days(){
        return Arrays.stream(AdvanceReminderDays.values()).map(d -> new KV<>(d.code, d.label)).toList();
    }
}
