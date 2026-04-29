package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.EnableStatus;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.domain.typehandlers.EnableStatusTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.YesNoStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * App 端用户实体。
 */
@Data
@TableName(value = "app_user", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class AppUser extends AbstractEntity {

    private String phone;
    private String nickname;
    private String avatarUrl;
    private String passwordHash;
    @TableField(typeHandler = EnableStatusTypeHandler.class)
    private EnableStatus status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus deleted;
}
