<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">我的交易</h1>
        <div class="subbar-actions">
          <router-link class="btn" to="/publish">发布</router-link>
        </div>
      </div>
    </div>

    <section class="tile parchment">
      <div class="tile-inner">
        <p class="eyebrow">My campus market</p>
        <h2 class="page-title">发布、收藏和订单。</h2>
        <div class="tabs">
          <button class="btn" :class="{ secondary: tab !== 'products' }" @click="tab='products'">我的发布</button>
          <button class="btn" :class="{ secondary: tab !== 'favorites' }" @click="tab='favorites'">我的收藏</button>
          <button class="btn" :class="{ secondary: tab !== 'orders' }" @click="tab='orders'">我的订单</button>
        </div>

        <div v-if="tab==='products'">
          <div v-if="!products.length" class="empty">还没有发布商品</div>
          <div v-else class="utility-grid">
            <article v-for="item in products" :key="item.id" class="product-card">
              <img class="cover product-shadow" :src="image(item.imageUrl)" alt="">
              <div>
                <h3 class="card-title">{{ item.title }}</h3>
                <p class="card-meta">{{ item.categoryName }} · <span class="badge">{{ statusText(item.status) }}</span></p>
                <p class="card-desc">{{ item.description || '暂无描述' }}</p>
              </div>
              <div class="card-bottom">
                <span class="price">￥{{ item.price }}</span>
                <button class="link" @click="edit(item)">编辑</button>
              </div>
              <div class="cta-row compact">
                <button class="btn pearl" :disabled="item.status==='SOLD'" @click="status(item.id, 'OFF_SALE')">下架</button>
                <button class="btn pearl" :disabled="item.status==='SOLD'" @click="status(item.id, 'ON_SALE')">上架</button>
              </div>
            </article>
          </div>
        </div>

        <div v-if="tab==='favorites'">
          <div v-if="!favorites.length" class="empty">还没有收藏商品</div>
          <div v-else class="utility-grid">
            <article v-for="item in favorites" :key="item.id" class="product-card">
              <img class="cover product-shadow" :src="image(item.imageUrl)" alt="">
              <h3 class="card-title">{{ item.title }}</h3>
              <p class="card-meta">{{ item.categoryName }} · {{ item.sellerName }}</p>
              <div class="card-bottom">
                <span class="price">￥{{ item.price }}</span>
                <button class="link" @click="unfav(item.id)">取消收藏</button>
              </div>
            </article>
          </div>
        </div>

        <div v-if="tab==='orders'">
          <div v-if="!orders.length" class="empty">暂无订单记录</div>
          <div v-else class="table-wrap">
            <table class="table">
              <thead>
                <tr>
                  <th>订单号</th>
                  <th>商品</th>
                  <th>买家</th>
                  <th>卖家</th>
                  <th>金额</th>
                  <th>状态</th>
                  <th>时间</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="o in orders" :key="o.id">
                  <td>{{ o.orderNo }}</td>
                  <td>{{ o.productTitle }}</td>
                  <td>{{ o.buyerName }}</td>
                  <td>{{ o.sellerName }}</td>
                  <td>￥{{ o.price }}</td>
                  <td><span class="badge">{{ o.status === 'DONE' ? '已成交' : o.status }}</span></td>
                  <td>{{ formatTime(o.createTime) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </section>

    <div v-if="editing" class="modal-mask" @click.self="editing=null">
      <div class="modal">
        <div class="modal-body">
          <p class="eyebrow">Edit listing</p>
          <h2 class="section-title">编辑商品</h2>
          <form class="form" @submit.prevent="save">
            <div class="form-grid">
              <input v-model.trim="editing.title" placeholder="商品标题" required>
              <select v-model="editing.categoryId" required>
                <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
              </select>
            </div>
            <input v-model.number="editing.price" type="number" step="0.01" min="0.01" required>
            <textarea v-model.trim="editing.description" rows="5"></textarea>
            <div class="cta-row">
              <button class="btn" type="submit">保存修改</button>
              <button class="btn secondary" type="button" @click="editing=null">关闭</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <div v-if="toast.text" class="toast" :class="{ error: toast.type === 'error' }">{{ toast.text }}</div>
  </section>
</template>

<script>
import { listCategories, listFavorites, myOrders, myProducts, removeFavorite, updateProduct, updateProductStatus } from '../api'

export default {
  data () {
    return {
      tab: 'products',
      categories: [],
      products: [],
      favorites: [],
      orders: [],
      editing: null,
      toast: { text: '', type: 'success' }
    }
  },
  watch: {
    tab () {
      this.load()
    }
  },
  async created () {
    this.categories = await listCategories()
    await this.load()
  },
  methods: {
    async load () {
      try {
        if (this.tab === 'products') this.products = await myProducts()
        if (this.tab === 'favorites') this.favorites = await listFavorites()
        if (this.tab === 'orders') this.orders = await myOrders()
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    image (url) {
      return url ? `http://localhost:8080${url}` : 'https://dummyimage.com/700x700/f5f5f7/1d1d1f&text=Item'
    },
    edit (item) {
      this.editing = { ...item }
    },
    async save () {
      try {
        await updateProduct(this.editing.id, this.editing)
        this.notice('修改成功')
        this.editing = null
        await this.load()
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    async status (id, status) {
      try {
        await updateProductStatus(id, status)
        this.notice('操作成功')
        await this.load()
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    async unfav (id) {
      try {
        await removeFavorite(id)
        this.notice('已取消收藏')
        await this.load()
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    statusText (status) {
      return { ON_SALE: '在售', OFF_SALE: '已下架', SOLD: '已售出' }[status] || status
    },
    formatTime (value) {
      return value ? String(value).replace('T', ' ').slice(0, 19) : '-'
    },
    notice (text, type = 'success') {
      this.toast = { text, type }
      clearTimeout(this.timer)
      this.timer = setTimeout(() => {
        this.toast.text = ''
      }, 2200)
    }
  }
}
</script>

<style scoped>
.compact {
  margin-top: 0;
}
</style>
