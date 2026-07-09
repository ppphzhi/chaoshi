# 后端文件说明文档

项目目录：`backend/`

## 1. 技术栈

- Spring Boot 2.7
- Spring Security
- JWT
- MyBatis
- MySQL 8
- Caffeine 缓存

## 2. 启动与构建

- 启动开发环境：`cd backend && mvn spring-boot:run`
- 打包：`cd backend && mvn clean package`
- 后端默认端口：`http://localhost:8088`

## 3. 配置文件

- `src/main/resources/application.yml`：主配置，端口、数据库、JWT、上传目录等。
- `src/main/resources/application-local.yml`：本地可选配置，通常用于 OSS 或本地开发覆盖。
- `src/main/resources/application-local.example.yml`：本地配置示例。

数据库连接默认指向：

- `jdbc:mysql://localhost:3306/campus_market`

## 4. 核心入口文件

- `src/main/java/com/campus/market/CampusMarketApplication.java`：Spring Boot 启动入口。
- `src/main/java/com/campus/market/config/SecurityConfig.java`：登录态、匿名访问、接口权限控制。
- `src/main/java/com/campus/market/config/CorsConfig.java`：跨域配置。
- `src/main/java/com/campus/market/config/WebMvcConfig.java`：静态资源和 MVC 相关配置。
- `src/main/java/com/campus/market/config/CacheConfig.java`：缓存配置。
- `src/main/java/com/campus/market/exception/GlobalExceptionHandler.java`：统一异常处理。

## 5. 控制器文件说明

- `controller/AuthController.java`：登录、注册。
- `controller/UserController.java`：个人信息、实名认证。
- `controller/ProductController.java`：商品列表、详情、发布、编辑、上下架、删除、图片上传。
- `controller/FavoriteController.java`：收藏、取消收藏、收藏列表。
- `controller/OrderController.java`：下单、我的订单、订单详情、完成、取消。
- `controller/CategoryController.java`：公开分类列表。
- `controller/AnnouncementController.java`：公开公告列表。
- `controller/HomeController.java`：首页展示位数据。
- `controller/ImageController.java`：图片上传、查看、签名链接。
- `controller/ReportController.java`：举报提交、我的举报。
- `controller/ReviewController.java`：评价提交、我的评价、用户评价、回复。
- `controller/AdminController.java`：后台统计、商品审核、用户管理、分类管理、公告管理、举报处理。
- `controller/AdminHomeShowcaseController.java`：首页展示位配置。

## 6. 服务层说明

- `service/ProductService.java`：商品领域主逻辑。
- `service/OrderService.java`：订单主逻辑和下单一致性控制。
- `service/UserService.java`：用户信息、实名认证、账户状态。
- `service/HomeShowcaseService.java`：首页展示位数据与缓存。
- `service/ImageStorageService.java`：图片存储、签名、读取。
- `service/CacheSupportService.java`：缓存辅助。

## 7. 持久层说明

- `mapper/*.java`：MyBatis 数据访问接口。
- `model/*.java`：实体、分页结果、响应体、登录信息等。
- `support/*.java`：查询、权限、分页等辅助逻辑。

## 8. 关键业务规则

### 8.1 登录与权限

- 登录使用 JWT。
- `Spring Security` 负责接口访问控制。
- 匿名用户可浏览公开商品、分类、公告、首页展示位。
- 管理员接口统一挂在 `/admin/**` 下。

### 8.2 商品与订单

- 商品支持发布、编辑、上下架、删除、详情、列表查询。
- 下单时使用数据库事务和行锁，避免重复购买。
- 订单完成、取消等状态变更统一走服务层。

### 8.3 收藏

- 收藏表使用 `user_id + product_id` 联合唯一约束，避免重复收藏。

### 8.4 图片

- 本地开发可使用 `uploads/`。
- 若配置 OSS，则图片相关接口会走签名 URL 或对象存储逻辑。

## 9. 主要接口前缀

- `/auth`：登录、注册
- `/users`：用户信息
- `/products`：商品
- `/favorites`：收藏
- `/orders`：订单
- `/categories`：分类
- `/announcements`：公告
- `/home`：首页展示位
- `/images`：图片上传、查看、签名
- `/reports`：举报
- `/reviews`：评价
- `/admin`：后台管理

## 10. 常见开发文件

- `pom.xml`：Maven 依赖与打包配置。
- `src/main/resources/application.yml`：后端运行必看配置。
- `sql/init.sql`：数据库初始化脚本。
- `uploads/`：本地图片存储目录。

## 11. 后端文件检查建议

- 改接口时，先改 controller，再同步 service、mapper、前端 `src/api/index.js`。
- 改权限时，同时检查 `SecurityConfig`、`LoginUser`、前端路由守卫和导航栏。
- 改订单 / 商品状态时，要同步检查事务和测试。
- 新增公开接口时，记得补 `SecurityConfig` 放行规则。
