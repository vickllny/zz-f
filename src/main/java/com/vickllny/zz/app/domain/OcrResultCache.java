package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.vickllny.zz.app.dto.license.LicenseInfoDTO;
import com.vickllny.zz.domain.AbstractEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "ocr_result_cache", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class OcrResultCache extends AbstractEntity {

    private String fileHash;
    private String ocrProvider;
    private String llmProvider;
    private String ocrRawText;
    private String ocrRawResult;
    private String llmRawResult;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private LicenseInfoDTO parsedResult;

    private BigDecimal confidence;
    private Integer hitCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
