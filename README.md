# 餐饮管理系统

> 综合型餐饮管理系统，支持堂食 / 外卖 / 外带全场景

## 技术栈

| 层次 | 技术 |
|------|------|
| 后端 | SpringBoot 3.2.5 + MyBatis-Plus 3.5.7 + MySQL 8.0 + JWT |
| 前端 | Vue 3 + Vite 5 + Element Plus 2.6 + ECharts 5 + Pinia |

## 项目结构

```
E:\work\ai\ai.learn.com\
├── restaurant-backend/      # SpringBoot 后端
│   ├── src/main/java/com/restaurant/
│   │   ├── common/          # 通用组件（JWT/Security/异常/响应）
│   │   └── modules/         # 业务模块
│   │       ├── system/      # 系统管理（用户/角色/权限）
│   │       ├── dish/        # 菜品管理
│   │       ├── order/       # 订单管理
│   │       ├── kitchen/     # 厨房看板
│   │       ├── member/      # 会员管理
│   │       ├── inventory/   # 库存管理
│   │       └── report/      # 数据报表
│   └── src/main/resources/
│       ├── application.yml  # 应用配置
│       └── mapper/          # MyBatis XML
│
├── restaurant-admin/        # Vue3 管理前端
│   └── src/
│       ├── views/           # 页面组件
│       ├── api/             # 接口封装
│       ├── stores/          # Pinia状态
│       ├── router/          # 路由配置
│       └── styles/          # 全局样式
│
└── docs/
    └── db/init.sql          # 数据库初始化脚本
```

## 快速启动

### 1. 初始化数据库

```bash
mysql -u root -p < docs/db/init.sql
```

### 2. 启动后端

修改 `restaurant-backend/src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/restaurant_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
    username: root
    password: 你的密码
```

然后用 Maven 启动：

```bash
cd restaurant-backend
mvn spring-boot:run
```

后端将在 `http://localhost:8080/api` 运行。

### 3. 启动前端

```bash
cd restaurant-admin
npm install
npm run dev
```

前端将在 `http://localhost:3000` 运行。

### 4. 登录

打开浏览器访问 `http://localhost:3000`

默认账号：`admin` / 密码需在数据库中设置（BCrypt加密）

## 功能模块

| 模块 | 功能描述 |
|------|---------|
| 🏠 首页概况 | 今日营收、订单数、会员数等核心指标 + ECharts图表 |
| 🍽️ 菜品管理 | 分类树形结构 + 菜品增删改查 + 上下架管理 |
| 📋 订单管理 | 全状态订单列表 + 收款/接单/取消/退款操作 |
| 👨‍🍳 厨房看板 | 深色大屏 + 实时出餐状态 + 超时预警 |
| 👥 会员管理 | 会员档案 + 充值 + 积分记录 + 优惠券 |
| 📦 库存管理 | 原料台账 + 采购入库 + 领用出库 + 库存预警 |
| 📊 数据报表 | 多维度营收分析 + 菜品销量排行 + 会员分析 |
| ⚙️ 系统管理 | 用户管理 + 角色权限（RBAC） |

## API 接口

所有接口前缀：`/api`

- 认证：`POST /auth/login`
- 菜品：`GET/POST/PUT/DELETE /dish/**`
- 订单：`GET/POST/PUT /order/**`
- 厨房：`GET/PUT /kitchen/**`
- 会员：`GET/POST/PUT /member/**`
- 库存：`GET/POST/PUT /inventory/**`
- 报表：`GET /report/**`

## 注意事项

1. Redis 为可选依赖，如无 Redis 环境，需注释掉相关配置
2. 图片上传功能需自行接入 OSS（目前仅支持 URL 输入）
3. 默认密码加密方式为 BCrypt，初始用户密码需通过 BCrypt 加密后写入数据库
