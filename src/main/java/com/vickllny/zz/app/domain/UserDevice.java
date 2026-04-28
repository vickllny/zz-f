package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.EnableStatus;
import com.vickllny.zz.app.domain.enums.PlatformType;
import com.vickllny.zz.app.domain.typehandlers.EnableStatusTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.PlatformTypeTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "user_device", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class UserDevice extends AbstractEntity {

    private Long userId;
    private String deviceId;
    @TableField(typeHandler = PlatformTypeTypeHandler.class)
    private PlatformType platform;
    private String pushToken;
    private String appVersion;
    private String systemVersion;
    @TableField(typeHandler = EnableStatusTypeHandler.class)
    private EnableStatus enabled;
    private LocalDateTime lastActiveTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
