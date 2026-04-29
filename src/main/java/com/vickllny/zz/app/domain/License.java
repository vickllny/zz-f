package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.LicenseStatus;
import com.vickllny.zz.app.domain.enums.RiskLevel;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.domain.typehandlers.LicenseStatusTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.RiskLevelTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.YesNoStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "license", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class License extends AbstractEntity {

    private Long shopId;

    private Long userId;

    private Long licenseTypeId;

    private String licenseName;

    private String licenseNo;

    private String holderName;

    private String issuingAuthority;

    private LocalDate issueDate;

    private LocalDate expireDate;

    @TableField(typeHandler = LicenseStatusTypeHandler.class)
    private LicenseStatus status;

    @TableField(typeHandler = RiskLevelTypeHandler.class)
    private RiskLevel riskLevel;

    private String remark;

    private String reminderConfig;

    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus confirmed;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus deleted;
}
