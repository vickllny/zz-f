package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.RenewalRecordStatus;
import com.vickllny.zz.app.domain.typehandlers.RenewalRecordStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "license_renewal_record", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class LicenseRenewalRecord extends AbstractEntity {

    private Long licenseId;
    private Long userId;
    private LocalDateTime oldExpireDate;
    private LocalDateTime newExpireDate;
    @TableField(typeHandler = RenewalRecordStatusTypeHandler.class)
    private RenewalRecordStatus status;
    private String remark;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
