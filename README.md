# Shop Demo

一个基于 Spring Boot 的在线商城后端项目，提供完整的电商业务接口。

## 技术栈

- **JDK 17**
- **Spring Boot 3.2**
- **MyBatis-Plus 3.5**
- **MySQL** - 数据存储
- **Redis** - 缓存 & 购物车
- **Spring Security + JWT** - 认证授权
- **Knife4j** - API 文档

## 功能模块

| 模块 | 说明 |
|------|------|
| 用户 | 注册、登录、个人信息管理、收货地址管理 |
| 商品 | 商品列表、详情、搜索、SKU 管理 |
| 分类 | 商品分类树形结构 |
| 购物车 | 添加、修改、删除、清空 |
| 订单 | 下单、订单列表、订单详情、状态管理 |
| 后台管理 | 数据看板、商品管理、分类管理 |
| 文件上传 | 图片上传 |

## 项目结构

```
src/main/java/com/shop/demo/
├── common/             # 公共组件 (Result, 异常处理, 工具类)
├── config/             # 配置类 (Security, Redis, MyBatis-Plus, Knife4j)
├── controller/         # 控制器层
├── service/            # 业务逻辑层
│   └── impl/
├── mapper/             # 数据访问层
├── entity/             # 实体类
├── dto/                # 请求参数对象
└── vo/                 # 响应视图对象
```

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0+
- Redis 6.0+

### 配置

编辑 `src/main/resources/application.yml`，修改数据库和 Redis 连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/shop_demo
    username: root
    password: root
  data:
    redis:
      host: localhost
      port: 6379
```

### 初始化数据库

项目提供了建表和初始数据脚本：

- `src/main/resources/schema.sql` - 表结构
- `src/main/resources/data.sql` - 初始数据

### 启动

```bash
mvn spring-boot:run
```

启动后访问 API 文档：http://localhost:8080/doc.html

## API 认证

使用 JWT Token 认证，在请求头中携带：

```
Authorization: Bearer <token>
```

## License

MIT
