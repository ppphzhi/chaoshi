# 校园二手交易平台

基于 vhr 微人事开发思路二次实现的校园二手交易平台，后端复用常见的 JWT 登录认证、RBAC 角色权限控制、全局异常处理等基础能力，并独立实现商品、收藏、订单、分类和交易统计等业务模块。

## 技术栈

- 后端：Spring Boot 2.7、Spring Security、JWT、MyBatis、MySQL
- 前端：Vue2、Vue Router、Axios、ECharts
- 数据库：MySQL 8

## 功能模块

- 用户注册、登录、JWT 鉴权
- 普通用户发布商品、上传图片、多条件分页检索商品
- 商品详情查看、信息编辑、上架、下架、售出状态管理
- 商品收藏，使用 `user_id + product_id` 联合唯一索引避免重复收藏
- 下单交易，使用事务和 `select ... for update` 保证订单与商品状态一致
- 管理员下架违规商品、维护全部分类
- 管理员查看月度成交订单、成交金额和热销商品统计图表
- 前端提供分页、空状态、加载状态、弹窗详情、统一消息提示和响应式布局
- 图片上传支持阿里云 OSS 私有 Bucket：数据库仅保存 `objectName`，前端通过后端接口获取 10 分钟临时签名 URL 后展示图片。

## 目录结构

```text
backend/   Spring Boot 后端
frontend/  Vue2 前端
sql/       MySQL 初始化脚本
docs/      接口说明文档
```

## 本地启动

### 1. 初始化数据库

使用 Navicat、DataGrip 或 MySQL 命令行执行：

```bash
mysql -uroot -p < sql/init.sql
```

默认数据库名：`campus_market`

默认账号：

| 用户名 | 密码 | 角色 |
| --- | --- | --- |
| admin | 123456 | 管理员 |
| alice | 123456 | 普通用户 |
| bob | 123456 | 普通用户 |

### 2. 启动后端

进入后端目录：

```bash
cd backend
mvn spring-boot:run
```

后端默认端口：`http://localhost:8080`

如需修改数据库账号密码，编辑：

```text
backend/src/main/resources/application.yml
```

### 4. 配置阿里云 OSS

复制 `backend/src/main/resources/application-local.example.yml` 为 `application-local.yml`，填入：

- `endpoint`
- `bucket-name`
- `access-key-id`
- `access-key-secret`

然后使用本地配置启动：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

没有配置 OSS 时，系统会自动使用本地 `uploads/` 目录作为开发环境兜底存储。

### 3. 启动前端

进入前端目录：

```bash
cd frontend
npm install
npm run serve
```

前端默认端口：`http://localhost:8081`

## 关键接口

详细接口见 [docs/API.md](docs/API.md)。

常用接口：

- `POST /auth/login` 登录
- `GET /products` 商品分页检索
- `POST /products` 发布商品
- `POST /favorites/{productId}` 收藏商品
- `POST /orders/{productId}` 下单
- `GET /admin/stats` 管理端交易统计

## 业务一致性说明

下单流程位于 `OrderService#create`：

1. 使用 `select * from product where id = ? for update` 锁定商品行。
2. 校验商品是否存在、是否在售、买家是否为卖家本人。
3. 更新商品状态为 `SOLD`。
4. 创建成交订单，订单状态为 `DONE`。
5. 任一步骤异常都会触发事务回滚。

## 简历描述参考

基于开源 vhr 微人事脚手架二次开发校园二手交易平台，复用 JWT 登录认证、RBAC 角色权限控制和全局异常处理等基础能力，独立完成后端核心业务接口开发。设计商品、收藏、订单、分类等核心数据表，通过联合唯一索引限制重复收藏；实现商品图片上传、多条件分页检索、商品上下架、收藏管理和订单创建功能。下单流程基于数据库事务控制，同步更新订单与商品售卖状态，保障交易数据一致性。开发平台交易统计接口，按月汇总成交订单、交易金额和热销商品数据，并配合前端完成可视化展示。
