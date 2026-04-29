package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.EnableStatus;
import com.vickllny.zz.app.domain.typehandlers.EnableStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "license_type", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class LicenseType extends AbstractEntity {

    private String typeCode;
    private String typeName;
    private String category;
    private String description;
    private Integer sortNo;
    @TableField(typeHandler = EnableStatusTypeHandler.class)
    private EnableStatus enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
