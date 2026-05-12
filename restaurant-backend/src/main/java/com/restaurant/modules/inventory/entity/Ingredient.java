package com.restaurant.modules.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 原料表
 */
@Data
@TableName("ingredient")
public class Ingredient {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String unit;

    private String specification;

    /** 当前库存数量 */
    private BigDecimal stockQty;

    /** 安全库存（预警线） */
    private BigDecimal safetyStock;

    /** 采购价格 */
    private BigDecimal purchasePrice;

    /** 状态: 1-正常 0-停用 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
