package com.restaurant.modules.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单主表
 */
@Data
@TableName("`order`")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 订单类型: 1-堂食 2-外卖 3-外带 */
    private Integer orderType;

    /** 桌台ID（堂食使用） */
    private Long tableId;

    /** 取餐码（外带使用） */
    private String pickupCode;

    /** 配送地址（外卖使用） */
    private String deliveryAddress;

    /** 会员ID */
    private Long memberId;

    /** 订单金额 */
    private BigDecimal totalAmount;

    /** 实付金额 */
    private BigDecimal payAmount;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 优惠券ID */
    private Long couponId;

    /**
     * 订单状态:
     * 0-待支付 1-已支付 2-已接单 3-制作中 4-已完成 5-已取消 6-已退款
     */
    private Integer status;

    /** 支付方式: 1-现金 2-微信 3-支付宝 4-会员余额 */
    private Integer payType;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 备注 */
    private String remark;

    @TableField(exist = false)
    private List<OrderDetail> details;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
