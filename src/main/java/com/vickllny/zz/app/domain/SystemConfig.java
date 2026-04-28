package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "system_config", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class SystemConfig extends AbstractEntity {

    private String configKey;
    private String configValue;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
