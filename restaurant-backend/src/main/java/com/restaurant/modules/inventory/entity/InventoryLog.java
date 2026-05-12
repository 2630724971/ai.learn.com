package com.restaurant.modules.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存变动日志
 */
@Data
@TableName("inventory_log")
public class InventoryLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long ingredientId;

    /** 变动类型: 1-采购入库 2-领用出库 3-盘点调整 4-损耗 */
    private Integer changeType;

    /** 变动数量（正数入库，负数出库） */
    private BigDecimal changeQty;

    /** 变动后库存 */
    private BigDecimal afterQty;

    private BigDecimal unitPrice;

    private String remark;

    private Long operatorId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
