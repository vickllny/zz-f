package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.EnableStatus;
import com.vickllny.zz.app.domain.typehandlers.EnableStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "membership_plan", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class MembershipPlan extends AbstractEntity {

    private String planCode;
    private String planName;
    private BigDecimal price;
    private Integer durationDays;
    private Integer maxLicenseCount;
    private Integer maxShopCount;
    private Integer smsQuota;
    private String description;
    @TableField(typeHandler = EnableStatusTypeHandler.class)
    private EnableStatus enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
