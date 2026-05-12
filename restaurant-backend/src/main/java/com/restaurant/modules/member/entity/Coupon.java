package com.restaurant.modules.member.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券实体
 */
@Data
@TableName("coupon")
public class Coupon {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 类型: 1-满减 2-折扣 3-无门槛 */
    private Integer type;

    /** 面值/折扣 */
    private BigDecimal value;

    /** 使用门槛（满多少可用） */
    private BigDecimal minAmount;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    /** 总发放数量 */
    private Integer totalCount;

    /** 已使用数量 */
    private Integer usedCount;

    /** 状态: 1-有效 0-失效 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
