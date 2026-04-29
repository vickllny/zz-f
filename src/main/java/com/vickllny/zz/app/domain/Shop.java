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

@Data
@TableName(value = "shop", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class Shop extends AbstractEntity {

    private Long ownerUserId;
    private String shopName;
    private String businessType;
    private String contactName;
    private String contactPhone;
    private String province;
    private String city;
    private String district;
    private String address;
    @TableField(typeHandler = EnableStatusTypeHandler.class)
    private EnableStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus deleted;
}
