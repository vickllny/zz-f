package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "operation_log", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class OperationLog extends AbstractEntity {

    private Long userId;
    private Long shopId;
    private String operationType;
    private String operationDesc;
    private String targetType;
    private Long targetId;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
}
