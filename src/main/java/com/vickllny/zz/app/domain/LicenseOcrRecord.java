package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.OcrRecordStatus;
import com.vickllny.zz.app.domain.typehandlers.OcrRecordStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "license_ocr_record", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class LicenseOcrRecord extends AbstractEntity {

    private Long licenseId;

    private Long fileResourceId;

    private Long userId;

    private String ocrProvider;

    private String rawResult;

    private String parsedResult;

    private BigDecimal confidence;

    @TableField(typeHandler = OcrRecordStatusTypeHandler.class)
    private OcrRecordStatus status;

    private String errorMessage;

    private LocalDateTime createdAt;
}
