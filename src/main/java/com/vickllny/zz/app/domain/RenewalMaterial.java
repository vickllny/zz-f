package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.domain.typehandlers.YesNoStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "renewal_material", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class RenewalMaterial extends AbstractEntity {

    private Long templateId;
    private String materialName;
    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus required;
    private String description;
    private Integer sortNo;
    private LocalDateTime createdAt;
}
