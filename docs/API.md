# 校园二手交易平台接口说明

## 认证

- `POST /auth/register` 注册普通用户
- `POST /auth/login` 登录，返回 `token`

登录后请求头携带：

```http
Authorization: Bearer <token>
```

## 商品

- `GET /products?keyword=&categoryId=&status=ON_SALE&page=1&size=10` 商品分页检索
- `GET /products/{id}` 商品详情
- `GET /products/mine` 我的发布
- `POST /products` 发布商品
- `PUT /products/{id}` 修改自己的商品
- `PUT /products/{id}/status?status=OFF_SALE` 上下架自己的商品
- `POST /products/upload` 上传商品图片，表单字段名为 `file`

商品状态：

- `ON_SALE` 在售
- `OFF_SALE` 下架
- `SOLD` 已售出

## 收藏

- `POST /favorites/{productId}` 收藏商品
- `DELETE /favorites/{productId}` 取消收藏
- `GET /favorites` 我的收藏

`favorite` 表使用 `uk_favorite_user_product(user_id, product_id)` 联合唯一索引防止重复收藏。

## 订单

- `POST /orders/{productId}` 下单
- `GET /orders/mine` 我的买入和卖出订单

下单逻辑使用数据库事务，先 `select ... for update` 锁定商品，再创建订单并同步更新商品状态为 `SOLD`。

## 管理员

管理员账号默认：`admin / 123456`

- `PUT /admin/products/{id}/status?status=OFF_SALE` 下架违规商品
- `GET /admin/categories` 分类列表
- `POST /admin/categories` 新增分类
- `PUT /admin/categories/{id}` 修改分类
- `DELETE /admin/categories/{id}` 删除分类
- `GET /admin/orders` 全部订单
- `GET /admin/stats` 月度成交与热销商品统计
