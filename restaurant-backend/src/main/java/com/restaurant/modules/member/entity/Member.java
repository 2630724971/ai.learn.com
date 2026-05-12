package com.restaurant.modules.member.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员实体
 */
@Data
@TableName("member")
public class Member {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String phone;

    /** 会员等级: 1-普通 2-银卡 3-金卡 4-钻石 */
    private Integer level;

    /** 积分 */
    private Integer points;

    /** 余额 */
    private BigDecimal balance;

    /** 累计消费金额 */
    private BigDecimal totalConsume;

    /** 状态: 1-正常 0-禁用 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
