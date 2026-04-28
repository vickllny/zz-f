package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.SmsScene;
import com.vickllny.zz.app.domain.enums.SmsStatus;
import com.vickllny.zz.app.domain.typehandlers.SmsSceneTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.SmsStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "sms_record", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class SmsRecord extends AbstractEntity {

    private Long userId;
    private String phone;
    @TableField(typeHandler = SmsSceneTypeHandler.class)
    private SmsScene scene;
    private String content;
    private String provider;
    @TableField(typeHandler = SmsStatusTypeHandler.class)
    private SmsStatus status;
    private String providerMsgId;
    private String failReason;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
