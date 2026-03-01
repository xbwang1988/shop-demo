# shop-demo 电商网站项目计划

## 1. 项目概述

基于 Spring Boot 的综合电商网站 Demo，涵盖用户、商品、购物车、订单、后台管理等核心模块。

## 2. 技术选型

| 层次 | 技术 | 版本 |
|------|------|------|
| 框架 | Spring Boot | 3.2.x |
| ORM | MyBatis-Plus | 3.5.x |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis (Spring Data Redis) | — |
| 认证 | Spring Security + JWT | — |
| API文档 | Knife4j (Swagger增强) | 4.x |
| 工具 | Lombok, MapStruct, Hutool | — |
| 构建 | Maven | 3.9+ |
| JDK | OpenJDK | 17 |

## 3. 数据库设计

### 3.1 用户表 (t_user)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(100) | 密码(BCrypt) |
| nickname | VARCHAR(50) | 昵称 |
| phone | VARCHAR(20) | 手机号 |
| email | VARCHAR(100) | 邮箱 |
| avatar | VARCHAR(255) | 头像URL |
| role | TINYINT | 角色: 0用户 1管理员 |
| status | TINYINT | 状态: 0禁用 1正常 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

### 3.2 用户地址表 (t_user_address)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| user_id | BIGINT | 用户ID |
| receiver_name | VARCHAR(50) | 收货人 |
| receiver_phone | VARCHAR(20) | 收货电话 |
| province | VARCHAR(50) | 省 |
| city | VARCHAR(50) | 市 |
| district | VARCHAR(50) | 区 |
| detail_address | VARCHAR(200) | 详细地址 |
| is_default | TINYINT | 是否默认地址 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

### 3.3 商品分类表 (t_category)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| name | VARCHAR(50) | 分类名称 |
| parent_id | BIGINT | 父分类ID, 0为顶级 |
| level | TINYINT | 层级: 1/2/3 |
| sort | INT | 排序值 |
| icon | VARCHAR(255) | 图标URL |
| status | TINYINT | 状态: 0禁用 1正常 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

### 3.4 商品表 (t_product)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| name | VARCHAR(200) | 商品名称 |
| category_id | BIGINT | 分类ID |
| brand | VARCHAR(100) | 品牌 |
| main_image | VARCHAR(255) | 主图URL |
| images | TEXT | 图片列表JSON |
| description | TEXT | 商品描述 |
| price | DECIMAL(10,2) | 价格 |
| stock | INT | 总库存 |
| sales | INT | 销量 |
| status | TINYINT | 状态: 0下架 1上架 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

### 3.5 商品SKU表 (t_product_sku)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| product_id | BIGINT | 商品ID |
| sku_name | VARCHAR(200) | SKU名称 |
| attrs | VARCHAR(500) | 规格属性JSON |
| price | DECIMAL(10,2) | SKU价格 |
| stock | INT | 库存 |
| image | VARCHAR(255) | SKU图片 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

### 3.6 订单表 (t_order)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| order_no | VARCHAR(32) | 订单编号 |
| user_id | BIGINT | 用户ID |
| total_amount | DECIMAL(10,2) | 订单总额 |
| pay_amount | DECIMAL(10,2) | 实付金额 |
| freight_amount | DECIMAL(10,2) | 运费 |
| status | TINYINT | 状态: 0待付款 1待发货 2待收货 3已完成 4已取消 5退款中 6已退款 |
| payment_type | TINYINT | 支付方式: 1支付宝 2微信 |
| payment_time | DATETIME | 支付时间 |
| delivery_time | DATETIME | 发货时间 |
| receive_time | DATETIME | 收货时间 |
| receiver_name | VARCHAR(50) | 收货人 |
| receiver_phone | VARCHAR(20) | 收货电话 |
| receiver_address | VARCHAR(500) | 收货地址 |
| remark | VARCHAR(500) | 订单备注 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

### 3.7 订单项表 (t_order_item)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| order_id | BIGINT | 订单ID |
| order_no | VARCHAR(32) | 订单编号 |
| product_id | BIGINT | 商品ID |
| sku_id | BIGINT | SKU ID |
| product_name | VARCHAR(200) | 商品名称(快照) |
| sku_attrs | VARCHAR(500) | SKU属性(快照) |
| product_image | VARCHAR(255) | 商品图片(快照) |
| price | DECIMAL(10,2) | 单价 |
| quantity | INT | 数量 |
| total_price | DECIMAL(10,2) | 小计 |
| create_time | DATETIME | 创建时间 |

## 4. API 接口清单

### 4.1 用户模块

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/user/register | 用户注册 |
| POST | /api/user/login | 用户登录 |
| GET | /api/user/info | 获取个人信息 |
| PUT | /api/user/info | 更新个人信息 |
| PUT | /api/user/password | 修改密码 |
| GET | /api/user/address/list | 地址列表 |
| POST | /api/user/address | 新增地址 |
| PUT | /api/user/address/{id} | 修改地址 |
| DELETE | /api/user/address/{id} | 删除地址 |
| PUT | /api/user/address/{id}/default | 设为默认地址 |

### 4.2 商品模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/category/tree | 分类树 |
| GET | /api/product/list | 商品列表(分页+筛选) |
| GET | /api/product/{id} | 商品详情 |
| GET | /api/product/search | 商品搜索 |

### 4.3 购物车模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/cart/list | 购物车列表 |
| POST | /api/cart/add | 添加购物车 |
| PUT | /api/cart/update | 修改数量 |
| DELETE | /api/cart/delete | 删除商品 |
| PUT | /api/cart/check | 选中/取消 |
| PUT | /api/cart/check-all | 全选/取消全选 |

### 4.4 订单模块

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/order/confirm | 确认订单(预览) |
| POST | /api/order/create | 创建订单 |
| GET | /api/order/list | 订单列表 |
| GET | /api/order/{orderNo} | 订单详情 |
| PUT | /api/order/{orderNo}/cancel | 取消订单 |
| POST | /api/order/{orderNo}/pay | 模拟支付 |
| PUT | /api/order/{orderNo}/receive | 确认收货 |

### 4.5 后台管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/admin/product | 新增商品 |
| PUT | /api/admin/product/{id} | 修改商品 |
| PUT | /api/admin/product/{id}/status | 上下架 |
| DELETE | /api/admin/product/{id} | 删除商品 |
| POST | /api/admin/category | 新增分类 |
| PUT | /api/admin/category/{id} | 修改分类 |
| DELETE | /api/admin/category/{id} | 删除分类 |
| GET | /api/admin/order/list | 订单管理列表 |
| PUT | /api/admin/order/{orderNo}/deliver | 发货 |
| PUT | /api/admin/order/{orderNo}/refund | 退款 |
| GET | /api/admin/user/list | 用户管理列表 |
| PUT | /api/admin/user/{id}/status | 禁用/启用用户 |
| GET | /api/admin/stats/dashboard | 数据统计面板 |

### 4.6 通用

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/upload | 文件上传 |

## 5. 项目包结构

```
com.shop.demo
├── config/           # 配置类 (Security, Redis, Swagger, MyBatis等)
├── common/
│   ├── result/       # 统一响应体 Result<T>
│   ├── exception/    # 全局异常处理
│   ├── constant/     # 常量定义
│   └── util/         # 工具类 (JWT, 分页等)
├── entity/           # 数据库实体
├── mapper/           # MyBatis Mapper
├── service/
│   └── impl/         # Service实现
├── controller/       # 控制器
├── dto/              # 请求参数对象
└── vo/               # 响应视图对象
```

## 6. 非功能需求

- 统一响应格式 `{ code, message, data }`
- 全局异常处理，业务异常返回友好提示
- 接口参数校验 (javax.validation)
- 逻辑删除 (MyBatis-Plus)
- 自动填充 create_time / update_time
- 密码 BCrypt 加密
- JWT Token 认证，Token 有效期 24h
- Redis 缓存购物车
- Knife4j API 文档，访问 /doc.html
