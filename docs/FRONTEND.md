# 前端文件说明文档

项目目录：`frontend/`

## 1. 技术栈

- Vue 2.7
- Vue Router 3
- Axios
- ECharts
- Vue CLI

## 2. 启动与构建

- 启动开发环境：`cd frontend && npm run serve`
- 构建生产版本：`cd frontend && npm run build`
- 自动化测试：`cd frontend && npm test`

默认开发端口：`http://localhost:8081`

## 3. 关键目录

- `src/`：前端源码
- `src/views/`：页面视图
- `src/components/`：可复用组件
- `src/router/`：路由配置
- `src/api/`：接口封装
- `src/utils/`：通用工具
- `public/`：静态资源
- `tests/`：前端回归测试

## 4. 核心入口文件

- `src/main.js`：应用入口，挂载 Vue 实例、路由和全局样式。
- `src/App.vue`：全局布局，顶部导航、退出登录、路由出口。
- `src/router/index.js`：前端路由、登录守卫、公开页与受限页控制。
- `src/api/request.js`：Axios 实例、请求头注入、401 统一处理、后端基地址。
- `src/api/index.js`：业务接口统一导出。
- `src/utils/display.js`：图片地址解析、金额格式化等展示工具。

## 5. 页面文件说明

- `src/views/Home.vue`：首页，展示精选内容、平台公告和快捷入口。
- `src/views/Login.vue`：登录 / 注册页。
- `src/views/Market.vue`：商品市场页，支持筛选、分页、详情、收藏、下单、举报。
- `src/views/Publish.vue`：发布商品页，提交闲置商品信息。
- `src/views/Mine.vue`：个人中心页，查看我的商品、订单、收藏、举报、评价等。
- `src/views/MessageCenter.vue`：消息中心页。
- `src/views/OrderDetail.vue`：订单详情页。
- `src/views/ReviewCenter.vue`：评价中心页。
- `src/views/Admin.vue`：后台管理页，包含商品、分类、用户、公告、举报、统计、首页展示位配置。

## 6. 路由说明

公开页面：

- `/` 首页
- `/login` 登录 / 注册
- `/market` 商品市场

受限页面：

- `/publish` 发布商品
- `/mine` 我的交易
- `/messages` 消息中心
- `/orders/:id` 订单详情
- `/reviews` 评价中心
- `/admin` 后台管理

路由守卫规则：

- 已登录用户访问 `/login` 时会跳转到 `/market`
- 未登录用户访问受限页会被导回 `/`
- `/market` 允许匿名浏览

## 7. API 依赖说明

前端请求统一走 `src/api/request.js`，当前后端地址写死为：

- `http://localhost:8088`

主要接口封装都在 `src/api/index.js` 中，页面通常只调用这里的函数，不直接拼接请求地址。

## 8. 常见页面职责

- 首页负责引导进入系统，并展示精选展示位。
- 市场页负责商品浏览和筛选，是匿名用户也能进入的核心公共页面。
- 发布页、我的交易、评价中心、后台页都依赖登录态。

## 9. 前端文件检查建议

- 修改路由后，同时确认导航栏和页面按钮的 `to` 路径一致。
- 修改接口名后，同时更新 `src/api/index.js` 和对应页面调用点。
- 修改显示文案后，优先检查 `src/views/` 下的页面是否出现乱码或重复提示。
- 任何会影响跳转和权限的改动，都建议同步补一条 `tests/frontend.routes.test.cjs` 回归测试。
