package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.EnableStatus;
import com.vickllny.zz.app.domain.enums.ShopMemberRole;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.domain.typehandlers.EnableStatusTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.ShopMemberRoleTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.YesNoStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "shop_member", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class ShopMember extends AbstractEntity {

    private Long shopId;
    private Long userId;
    @TableField(typeHandler = ShopMemberRoleTypeHandler.class)
    private ShopMemberRole role;
    @TableField(typeHandler = EnableStatusTypeHandler.class)
    private EnableStatus status;
    private LocalDateTime joinedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus deleted;
}
