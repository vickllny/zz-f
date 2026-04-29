package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.ReminderTaskStatus;
import com.vickllny.zz.app.domain.enums.ReminderType;
import com.vickllny.zz.app.domain.typehandlers.ReminderTaskStatusTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.ReminderTypeTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "reminder_task", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class ReminderTask extends AbstractEntity {

    private Long licenseId;
    private Long shopId;
    private Long userId;
    private LocalDateTime remindTime;
    @TableField(typeHandler = ReminderTypeTypeHandler.class)
    private ReminderType remindType;
    private String title;
    private String content;
    @TableField(typeHandler = ReminderTaskStatusTypeHandler.class)
    private ReminderTaskStatus status;
    private LocalDateTime sentAt;
    private String failReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
