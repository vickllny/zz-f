package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.domain.typehandlers.YesNoStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "ai_usage_record", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class AiUsageRecord extends AbstractEntity {

    private Long userId;
    private String taskId;
    private String usageType;
    private String provider;
    private LocalDate usageDate;
    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus success;
    private BigDecimal costAmount;
    private LocalDateTime createdAt;
}
