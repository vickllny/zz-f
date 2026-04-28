package com.vickllny.zz.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public abstract class AbstractEntity {

    @TableId
    protected Long id;

}
