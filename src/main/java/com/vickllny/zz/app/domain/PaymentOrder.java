package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.PayChannel;
import com.vickllny.zz.app.domain.enums.PaymentStatus;
import com.vickllny.zz.app.domain.typehandlers.PayChannelTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.PaymentStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "payment_order", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class PaymentOrder extends AbstractEntity {

    private String orderNo;
    private Long userId;
    private Long planId;
    private BigDecimal amount;
    @TableField(typeHandler = PayChannelTypeHandler.class)
    private PayChannel payChannel;
    @TableField(typeHandler = PaymentStatusTypeHandler.class)
    private PaymentStatus payStatus;
    private String transactionId;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
