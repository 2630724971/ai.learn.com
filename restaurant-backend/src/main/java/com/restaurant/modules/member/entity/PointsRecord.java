package com.restaurant.modules.member.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分变动记录
 */
@Data
@TableName("points_record")
public class PointsRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long memberId;

    /** 变动类型: 1-消费获取 2-兑换消耗 3-手动调整 4-充值赠送 */
    private Integer changeType;

    /** 变动积分（正数增加，负数减少） */
    private Integer changePoints;

    /** 变动后积分 */
    private Integer afterPoints;

    private String remark;

    private Long orderId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
