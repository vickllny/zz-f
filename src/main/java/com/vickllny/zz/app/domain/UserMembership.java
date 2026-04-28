package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.MembershipStatus;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.domain.typehandlers.MembershipStatusTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.YesNoStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "user_membership", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class UserMembership extends AbstractEntity {

    private Long userId;
    private Long planId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @TableField(typeHandler = MembershipStatusTypeHandler.class)
    private MembershipStatus status;
    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus autoRenew;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
