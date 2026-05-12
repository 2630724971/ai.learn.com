package com.restaurant.modules.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限实体
 */
@Data
@TableName("sys_permission")
public class SysPermission {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String permName;

    private String permCode;

    /** 类型: menu-菜单 button-按钮 api-接口 */
    private String permType;

    private Long parentId;

    private Integer sortOrder;

    private String path;

    private String icon;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
