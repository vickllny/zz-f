package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.OcrTaskStatus;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.domain.typehandlers.OcrTaskStatusTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.YesNoStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "ocr_task", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class OcrTask extends AbstractEntity {

    private String taskId;
    private Long userId;
    private Long shopId;
    private Long licenseId;
    private Long fileResourceId;
    private String fileHash;
    private String fileKey;
    private String fileName;
    private Long fileSize;
    private String mimeType;
    @TableField(typeHandler = OcrTaskStatusTypeHandler.class)
    private OcrTaskStatus status;
    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus fromCache;
    private String ocrProvider;
    private String llmProvider;
    private String ocrRawText;
    private String ocrRawResult;
    private String llmRawResult;
    private String parsedResult;
    private BigDecimal confidence;
    private String failReason;
    private Integer retryCount;
    private Integer maxRetryCount;
    private LocalDateTime createdAt;
    private LocalDateTime uploadedAt;
    private LocalDateTime queuedAt;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime updatedAt;
}
