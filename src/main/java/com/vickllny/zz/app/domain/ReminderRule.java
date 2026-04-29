package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.EnableStatus;
import com.vickllny.zz.app.domain.enums.ReminderType;
import com.vickllny.zz.app.domain.typehandlers.EnableStatusTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.ReminderTypeTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "reminder_rule", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class ReminderRule extends AbstractEntity {

    private Long licenseId;
    private Integer remindDaysBefore;
    @TableField(typeHandler = ReminderTypeTypeHandler.class)
    private ReminderType remindType;
    @TableField(typeHandler = EnableStatusTypeHandler.class)
    private EnableStatus enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
