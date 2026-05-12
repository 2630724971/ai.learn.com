package com.restaurant.modules.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单明细表
 */
@Data
@TableName("order_detail")
public class OrderDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long dishId;

    private String dishName;

    private String dishImage;

    private BigDecimal unitPrice;

    private Integer quantity;

    private BigDecimal subtotal;

    /** 口味备注 */
    private String flavorNote;

    /** 制作状态: 0-待制作 1-制作中 2-已完成 */
    private Integer makeStatus;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
