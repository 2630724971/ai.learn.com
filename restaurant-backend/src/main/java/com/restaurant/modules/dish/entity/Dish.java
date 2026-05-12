package com.restaurant.modules.dish.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品实体
 */
@Data
@TableName("dish")
public class Dish {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Long categoryId;

    private BigDecimal price;

    private String image;

    private String description;

    /** 状态: 1-上架 0-下架 */
    private Integer status;

    private Integer sortOrder;

    /** 是否推荐: 1-是 0-否 */
    private Integer recommended;

    /** 口味描述，JSON格式 */
    private String flavors;

    private BigDecimal costPrice;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
