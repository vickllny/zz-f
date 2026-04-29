package com.vickllny.zz.app.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OcrTaskStatus implements CodeEnum<Integer> {

    CREATED(1),
    UPLOADED(2),
    QUEUED(4),
    PROCESSING(8),
    SUCCESS(16),
    FAILED(32),
    FAILED_UPLOAD(64),
    CANCELLED(128);

    private final Integer code;

    public boolean canTransitionTo(OcrTaskStatus target) {
        if (target == null) {
            return false;
        }
        return this.code <= target.code;
    }
}
