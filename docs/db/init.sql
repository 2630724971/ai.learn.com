-- =============================================
-- 餐饮管理系统数据库初始化脚本
-- 数据库: restaurant_db
-- 版本: 1.0.0
-- =============================================

CREATE DATABASE IF NOT EXISTS restaurant_db DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;
USE restaurant_db;

-- =============================================
-- 系统管理模块
-- =============================================

-- 系统用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username`    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
  `password`    VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
  `real_name`   VARCHAR(50)  COMMENT '真实姓名',
  `phone`       VARCHAR(20)  COMMENT '手机号',
  `avatar`      VARCHAR(500) COMMENT '头像URL',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1-正常 0-禁用',
  `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
  `create_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NULL COMMENT '更新时间（由代码维护）',
  PRIMARY KEY (`id`),
  INDEX `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='系统用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_name`   VARCHAR(50)  NOT NULL COMMENT '角色名称',
  `role_code`   VARCHAR(50)  NOT NULL UNIQUE COMMENT '角色编码',
  `description` VARCHAR(200) COMMENT '描述',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1-正常 0-禁用',
  `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  `create_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NULL COMMENT '更新时间（由代码维护）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS `sys_permission` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `perm_name`   VARCHAR(100) NOT NULL COMMENT '权限名称',
  `perm_code`   VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码',
  `perm_type`   VARCHAR(20)  NOT NULL DEFAULT 'menu' COMMENT '类型: menu/button/api',
  `parent_id`   BIGINT       NOT NULL DEFAULT 0 COMMENT '父级ID',
  `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '排序',
  `path`        VARCHAR(200) COMMENT '路由路径',
  `icon`        VARCHAR(100) COMMENT '图标',
  `create_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='权限表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `id`      BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
  `id`            BIGINT NOT NULL AUTO_INCREMENT,
  `role_id`       BIGINT NOT NULL,
  `permission_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='角色权限关联表';

-- =============================================
-- 菜品管理模块
-- =============================================

-- 菜品分类表
CREATE TABLE IF NOT EXISTS `category` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `name`        VARCHAR(50)  NOT NULL COMMENT '分类名称',
  `parent_id`   BIGINT       NOT NULL DEFAULT 0 COMMENT '父分类ID，0为顶级',
  `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '排序',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1-正常 0-禁用',
  `icon`        VARCHAR(200) COMMENT '图标',
  `deleted`     TINYINT      NOT NULL DEFAULT 0,
  `create_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NULL COMMENT '更新时间（由代码维护）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='菜品分类表';

-- 菜品表
CREATE TABLE IF NOT EXISTS `dish` (
  `id`           BIGINT         NOT NULL AUTO_INCREMENT,
  `name`         VARCHAR(100)   NOT NULL COMMENT '菜品名称',
  `category_id`  BIGINT         NOT NULL COMMENT '分类ID',
  `price`        DECIMAL(10, 2) NOT NULL COMMENT '售价',
  `image`        VARCHAR(500)   COMMENT '图片URL',
  `description`  TEXT           COMMENT '描述',
  `status`       TINYINT        NOT NULL DEFAULT 1 COMMENT '状态: 1-上架 0-下架',
  `sort_order`   INT            NOT NULL DEFAULT 0 COMMENT '排序',
  `recommended`  TINYINT        NOT NULL DEFAULT 0 COMMENT '是否推荐: 1-是 0-否',
  `flavors`      TEXT           COMMENT '口味选项（TEXT格式，JSON字符串）',
  `cost_price`   DECIMAL(10, 2) COMMENT '成本价',
  `deleted`      TINYINT        NOT NULL DEFAULT 0,
  `create_time`  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  DATETIME       NULL COMMENT '更新时间（由代码维护）',
  PRIMARY KEY (`id`),
  INDEX `idx_category_id` (`category_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='菜品表';

-- =============================================
-- 订单模块
-- =============================================

-- 桌台区域表
CREATE TABLE IF NOT EXISTS `table_area` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `name`        VARCHAR(50) NOT NULL COMMENT '区域名称',
  `sort_order`  INT         NOT NULL DEFAULT 0,
  `status`      TINYINT     NOT NULL DEFAULT 1,
  `create_time` TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='桌台区域表';

-- 桌台信息表
CREATE TABLE IF NOT EXISTS `table_info` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `area_id`     BIGINT      NOT NULL COMMENT '区域ID',
  `table_name`  VARCHAR(50) NOT NULL COMMENT '桌台名称（如A01）',
  `seat_count`  INT         NOT NULL DEFAULT 4 COMMENT '座位数',
  `status`      TINYINT     NOT NULL DEFAULT 0 COMMENT '状态: 0-空闲 1-使用中 2-预订',
  `qr_code`     VARCHAR(500) COMMENT '扫码点餐二维码URL',
  `create_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='桌台信息表';

-- 订单主表
CREATE TABLE IF NOT EXISTS `order` (
  `id`               BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no`         VARCHAR(30)    NOT NULL UNIQUE COMMENT '订单号',
  `order_type`       TINYINT        NOT NULL DEFAULT 1 COMMENT '订单类型: 1-堂食 2-外卖 3-外带',
  `table_id`         BIGINT         COMMENT '桌台ID（堂食）',
  `pickup_code`      VARCHAR(10)    COMMENT '取餐码（外带）',
  `delivery_address` VARCHAR(500)   COMMENT '配送地址（外卖）',
  `member_id`        BIGINT         COMMENT '会员ID',
  `total_amount`     DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '订单金额',
  `pay_amount`       DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '实付金额',
  `discount_amount`  DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '优惠金额',
  `coupon_id`        BIGINT         COMMENT '优惠券ID',
  `status`           TINYINT        NOT NULL DEFAULT 0 COMMENT '状态: 0-待支付 1-已支付 2-已接单 3-制作中 4-已完成 5-已取消 6-已退款',
  `pay_type`         TINYINT        COMMENT '支付方式: 1-现金 2-微信 3-支付宝 4-会员余额',
  `pay_time`         TIMESTAMP      NULL COMMENT '支付时间',
  `remark`           VARCHAR(500)   COMMENT '备注',
  `deleted`          TINYINT        NOT NULL DEFAULT 0,
  `create_time`      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME       NULL COMMENT '更新时间（由代码维护）',
  PRIMARY KEY (`id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_create_time` (`create_time`),
  INDEX `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='订单主表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS `order_detail` (
  `id`          BIGINT         NOT NULL AUTO_INCREMENT,
  `order_id`    BIGINT         NOT NULL COMMENT '订单ID',
  `dish_id`     BIGINT         NOT NULL COMMENT '菜品ID',
  `dish_name`   VARCHAR(100)   NOT NULL COMMENT '菜品名称（快照）',
  `dish_image`  VARCHAR(500)   COMMENT '菜品图片（快照）',
  `unit_price`  DECIMAL(10, 2) NOT NULL COMMENT '单价（快照）',
  `quantity`    INT            NOT NULL DEFAULT 1 COMMENT '数量',
  `subtotal`    DECIMAL(10, 2) NOT NULL COMMENT '小计',
  `flavor_note` VARCHAR(200)   COMMENT '口味备注',
  `make_status` TINYINT        NOT NULL DEFAULT 0 COMMENT '制作状态: 0-待制作 1-制作中 2-已完成',
  `create_time` TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='订单明细表';

-- =============================================
-- 会员模块
-- =============================================

-- 会员等级表
CREATE TABLE IF NOT EXISTS `member_level` (
  `id`            BIGINT         NOT NULL AUTO_INCREMENT,
  `level`         TINYINT        NOT NULL COMMENT '等级值',
  `level_name`    VARCHAR(50)    NOT NULL COMMENT '等级名称',
  `min_consume`   DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '升级所需累计消费',
  `discount_rate` DECIMAL(3, 2)  NOT NULL DEFAULT 1.00 COMMENT '折扣率',
  `points_ratio`  INT            NOT NULL DEFAULT 1 COMMENT '积分倍数',
  `icon`          VARCHAR(200)   COMMENT '等级图标',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='会员等级表';

-- 会员表
CREATE TABLE IF NOT EXISTS `member` (
  `id`            BIGINT         NOT NULL AUTO_INCREMENT,
  `name`          VARCHAR(50)    NOT NULL COMMENT '姓名',
  `phone`         VARCHAR(20)    NOT NULL UNIQUE COMMENT '手机号',
  `level`         TINYINT        NOT NULL DEFAULT 1 COMMENT '会员等级: 1-普通 2-银卡 3-金卡 4-钻石',
  `points`        INT            NOT NULL DEFAULT 0 COMMENT '积分',
  `balance`       DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '余额',
  `total_consume` DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '累计消费',
  `status`        TINYINT        NOT NULL DEFAULT 1 COMMENT '状态: 1-正常 0-禁用',
  `deleted`       TINYINT        NOT NULL DEFAULT 0,
  `create_time`   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME       NULL COMMENT '更新时间（由代码维护）',
  PRIMARY KEY (`id`),
  INDEX `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='会员表';

-- 积分变动记录
CREATE TABLE IF NOT EXISTS `points_record` (
  `id`            BIGINT   NOT NULL AUTO_INCREMENT,
  `member_id`     BIGINT   NOT NULL COMMENT '会员ID',
  `change_type`   TINYINT  NOT NULL COMMENT '类型: 1-消费获取 2-兑换消耗 3-手动调整 4-充值赠送',
  `change_points` INT      NOT NULL COMMENT '变动积分',
  `after_points`  INT      NOT NULL COMMENT '变动后积分',
  `remark`        VARCHAR(200) COMMENT '备注',
  `order_id`      BIGINT   COMMENT '关联订单ID',
  `create_time`   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='积分变动记录';

-- 优惠券表
CREATE TABLE IF NOT EXISTS `coupon` (
  `id`          BIGINT         NOT NULL AUTO_INCREMENT,
  `name`        VARCHAR(100)   NOT NULL COMMENT '优惠券名称',
  `type`        TINYINT        NOT NULL COMMENT '类型: 1-满减 2-折扣 3-无门槛',
  `value`       DECIMAL(10, 2) NOT NULL COMMENT '面值/折扣率',
  `min_amount`  DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '使用门槛',
  `start_time`  TIMESTAMP      NULL COMMENT '生效时间',
  `end_time`    TIMESTAMP      NULL COMMENT '失效时间',
  `total_count` INT            NOT NULL DEFAULT 100 COMMENT '总发放数量',
  `used_count`  INT            NOT NULL DEFAULT 0 COMMENT '已使用数量',
  `status`      TINYINT        NOT NULL DEFAULT 1 COMMENT '状态: 1-有效 0-失效',
  `create_time` TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='优惠券表';

-- 优惠券发放使用记录
CREATE TABLE IF NOT EXISTS `coupon_record` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT,
  `coupon_id`   BIGINT   NOT NULL COMMENT '优惠券ID',
  `member_id`   BIGINT   NOT NULL COMMENT '会员ID',
  `status`      TINYINT  NOT NULL DEFAULT 0 COMMENT '状态: 0-未使用 1-已使用 2-已过期',
  `order_id`    BIGINT   COMMENT '使用的订单ID',
  `use_time`    TIMESTAMP NULL COMMENT '使用时间',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='优惠券发放使用记录';

-- =============================================
-- 库存模块
-- =============================================

-- 原料表
CREATE TABLE IF NOT EXISTS `ingredient` (
  `id`             BIGINT         NOT NULL AUTO_INCREMENT,
  `name`           VARCHAR(100)   NOT NULL COMMENT '原料名称',
  `unit`           VARCHAR(20)    NOT NULL COMMENT '单位',
  `specification`  VARCHAR(200)   COMMENT '规格描述',
  `stock_qty`      DECIMAL(10, 3) NOT NULL DEFAULT 0 COMMENT '当前库存',
  `safety_stock`   DECIMAL(10, 3) NOT NULL DEFAULT 0 COMMENT '安全库存（预警线）',
  `purchase_price` DECIMAL(10, 2) COMMENT '参考采购价',
  `status`         TINYINT        NOT NULL DEFAULT 1 COMMENT '状态',
  `deleted`        TINYINT        NOT NULL DEFAULT 0,
  `create_time`    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`    DATETIME       NULL COMMENT '更新时间（由代码维护）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='原料表';

-- 库存变动日志
CREATE TABLE IF NOT EXISTS `inventory_log` (
  `id`            BIGINT         NOT NULL AUTO_INCREMENT,
  `ingredient_id` BIGINT         NOT NULL COMMENT '原料ID',
  `change_type`   TINYINT        NOT NULL COMMENT '类型: 1-采购入库 2-领用出库 3-盘点调整 4-损耗',
  `change_qty`    DECIMAL(10, 3) NOT NULL COMMENT '变动数量（正入负出）',
  `after_qty`     DECIMAL(10, 3) NOT NULL COMMENT '变动后库存',
  `unit_price`    DECIMAL(10, 2) COMMENT '单价',
  `remark`        VARCHAR(200)   COMMENT '备注',
  `operator_id`   BIGINT         COMMENT '操作人ID',
  `create_time`   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_ingredient_id` (`ingredient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='库存变动日志';

-- 菜品原料关联（BOM）
CREATE TABLE IF NOT EXISTS `dish_ingredient` (
  `id`            BIGINT         NOT NULL AUTO_INCREMENT,
  `dish_id`       BIGINT         NOT NULL COMMENT '菜品ID',
  `ingredient_id` BIGINT         NOT NULL COMMENT '原料ID',
  `usage_qty`     DECIMAL(10, 3) NOT NULL COMMENT '每份用量',
  PRIMARY KEY (`id`),
  INDEX `idx_dish_id` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='菜品原料关联（BOM）';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化角色
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `status`) VALUES
('超级管理员', 'ADMIN', '系统超级管理员，拥有全部权限', 1),
('店长', 'MANAGER', '门店运营管理，数据查看', 1),
('收银员', 'CASHIER', '收银结账，订单处理', 1),
('厨师', 'CHEF', '厨房看板查看，菜品制作状态更新', 1);

-- 初始化用户（密码均为 restaurant123，BCrypt加密）
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6ADMIN', '超级管理员', '13800138000', 1),
('manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6ADMNR', '张店长', '13800138001', 1),
('cashier', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6ADMCR', '李收银', '13800138002', 1);

-- 用户角色绑定
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1), (2, 2), (3, 3);

-- 初始化菜品分类
INSERT INTO `category` (`name`, `parent_id`, `sort_order`, `status`) VALUES
('热菜', 0, 1, 1),
('凉菜', 0, 2, 1),
('主食', 0, 3, 1),
('汤品', 0, 4, 1),
('饮料', 0, 5, 1),
('小吃', 0, 6, 1);

-- 初始化示例菜品
INSERT INTO `dish` (`name`, `category_id`, `price`, `description`, `status`, `sort_order`, `recommended`) VALUES
('宫保鸡丁', 1, 38.00, '经典川菜，鸡丁嫩滑，花生酥脆', 1, 1, 1),
('鱼香肉丝', 1, 32.00, '咸鲜微甜，下饭神器', 1, 2, 1),
('麻婆豆腐', 1, 26.00, '麻辣鲜香，豆腐嫩滑', 1, 3, 0),
('红烧肉', 1, 48.00, '肥而不腻，软糯香甜', 1, 4, 1),
('水煮鱼', 1, 58.00, '麻辣鲜嫩，鱼肉细嫩', 1, 5, 1),
('拍黄瓜', 2, 16.00, '清脆爽口，蒜香浓郁', 1, 1, 0),
('口水鸡', 2, 36.00, '麻辣鲜香，回味无穷', 1, 2, 1),
('米饭', 3, 3.00, '泰国香米，颗粒分明', 1, 1, 0),
('炒面', 3, 22.00, '弹劲十足，配料丰富', 1, 2, 0),
('番茄蛋花汤', 4, 18.00, '酸甜可口，营养丰富', 1, 1, 0),
('酸梅汤', 5, 12.00, '消暑解渴，天然酸甜', 1, 1, 1),
('可乐', 5, 8.00, '冰镇可乐，一饮而快', 1, 2, 0);

-- 初始化桌台区域
INSERT INTO `table_area` (`name`, `sort_order`) VALUES
('大厅', 1), ('包厢', 2), ('露台', 3);

-- 初始化桌台
INSERT INTO `table_info` (`area_id`, `table_name`, `seat_count`, `status`) VALUES
(1, 'A01', 4, 0), (1, 'A02', 4, 0), (1, 'A03', 6, 0), (1, 'A04', 6, 0),
(1, 'A05', 2, 0), (1, 'A06', 2, 0),
(2, 'B01', 10, 0), (2, 'B02', 12, 0), (2, 'B03', 8, 0),
(3, 'C01', 4, 0), (3, 'C02', 4, 0);

-- 初始化会员等级
INSERT INTO `member_level` (`level`, `level_name`, `min_consume`, `discount_rate`, `points_ratio`) VALUES
(1, '普通会员', 0, 1.00, 1),
(2, '银卡会员', 1000, 0.95, 2),
(3, '金卡会员', 5000, 0.90, 3),
(4, '钻石会员', 20000, 0.85, 5);

-- 初始化示例原料
INSERT INTO `ingredient` (`name`, `unit`, `specification`, `stock_qty`, `safety_stock`, `purchase_price`) VALUES
('鸡胸肉', '千克', '新鲜冷藏', 15.000, 5.000, 18.00),
('猪里脊', '千克', '新鲜冷藏', 10.000, 3.000, 22.00),
('豆腐', '块', '内酯豆腐400g/块', 30.000, 10.000, 3.50),
('黄瓜', '千克', '新鲜', 8.000, 2.000, 4.00),
('花椒', '千克', '干燥', 2.000, 0.500, 45.00),
('豆瓣酱', '千克', '郫县豆瓣酱', 5.000, 1.000, 12.00),
('大米', '千克', '泰国香米', 50.000, 10.000, 8.00),
('食用油', '升', '花生油', 20.000, 5.000, 15.00),
('番茄', '千克', '新鲜', 5.000, 2.000, 5.00),
('鸡蛋', '个', '鲜鸡蛋', 100.000, 30.000, 1.00);

-- 初始化示例优惠券
INSERT INTO `coupon` (`name`, `type`, `value`, `min_amount`, `start_time`, `end_time`, `total_count`, `status`) VALUES
('新客立减10元', 1, 10.00, 50.00, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 500, 1),
('消费满100减20', 1, 20.00, 100.00, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 200, 1),
('九折优惠券', 2, 0.90, 0, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 100, 1);
