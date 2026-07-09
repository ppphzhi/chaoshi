# 文件说明总览

这份文档用来快速定位前后端代码的职责。

## 前端

- 入口：`frontend/src/main.js`
- 全局布局：`frontend/src/App.vue`
- 路由：`frontend/src/router/index.js`
- 接口封装：`frontend/src/api/request.js`、`frontend/src/api/index.js`
- 页面：`frontend/src/views/`
- 通用工具：`frontend/src/utils/`
- 回归测试：`frontend/tests/`

详细说明见：

- [前端文件说明文档](./FRONTEND.md)

## 后端

- 入口：`backend/src/main/java/com/campus/market/CampusMarketApplication.java`
- 安全配置：`backend/src/main/java/com/campus/market/config/`
- 接口层：`backend/src/main/java/com/campus/market/controller/`
- 业务层：`backend/src/main/java/com/campus/market/service/`
- 数据层：`backend/src/main/java/com/campus/market/mapper/`
- 模型层：`backend/src/main/java/com/campus/market/model/`

详细说明见：

- [后端文件说明文档](./BACKEND.md)

## 数据与配置

- 初始化脚本：`sql/init.sql`
- 后端配置：`backend/src/main/resources/`
- 前端配置：`frontend/package.json`

## 你以后最常查的几个文件

- `frontend/src/router/index.js`
- `frontend/src/api/index.js`
- `frontend/src/views/Home.vue`
- `frontend/src/views/Market.vue`
- `backend/src/main/java/com/campus/market/config/SecurityConfig.java`
- `backend/src/main/java/com/campus/market/controller/ProductController.java`
- `backend/src/main/java/com/campus/market/controller/OrderController.java`
