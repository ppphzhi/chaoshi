<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">我的交易</h1>
        <div class="subbar-actions">
          <router-link class="btn" to="/publish">发布商品</router-link>
        </div>
      </div>
    </div>

    <section class="tile parchment">
      <div class="tile-inner">
        <p class="eyebrow">个人中心</p>
        <h2 class="page-title">管理你的资料、商品和订单</h2>
        <div class="tabs">
          <button class="btn" :class="{ secondary: tab !== 'profile' }" @click="tab='profile'">个人资料</button>
          <button class="btn" :class="{ secondary: tab !== 'products' }" @click="tab='products'">商品管理</button>
          <button class="btn" :class="{ secondary: tab !== 'favorites' }" @click="tab='favorites'">收藏商品</button>
          <button class="btn" :class="{ secondary: tab !== 'orders' }" @click="tab='orders'">订单记录</button>
        </div>

        <div v-if="tab==='profile'" class="utility-card profile-card">
          <h3 class="section-title">个人资料</h3>
          <p class="card-meta">实名认证状态：<span class="badge">{{ verifyText(profile.verifyStatus) }}</span></p>
          <form class="form" @submit.prevent="saveProfile">
            <div class="form-grid">
              <input v-model.trim="profile.nickname" placeholder="昵称">
              <input v-model.trim="profile.phone" placeholder="手机号">
            </div>
            <textarea v-model.trim="profile.bio" placeholder="个人简介"></textarea>
            <button class="btn" type="submit">保存资料</button>
          </form>
          <form class="form verify-form" @submit.prevent="submitRealName">
            <div class="form-grid">
              <input v-model.trim="verify.realName" placeholder="真实姓名" required>
              <input v-model.trim="verify.campusNo" placeholder="学号/工号" required>
            </div>
            <input v-model.trim="verify.phone" placeholder="认证手机号">
            <button class="btn secondary" type="submit">提交实名审核</button>
          </form>
        </div>

        <div v-if="tab==='products'">
          <div v-if="!products.length" class="empty">你还没有发布商品</div>
          <div v-else class="utility-grid">
            <article v-for="item in products" :key="item.id" class="product-card">
              <img class="cover product-shadow" :src="image(item.imageUrl)" alt="" @error="fallbackImage">
              <div>
                <h3 class="card-title">{{ item.title }}</h3>
                <p class="card-meta">{{ item.categoryName }} · {{ item.quality || '-' }} · <span class="badge">{{ statusText(item.status) }}</span></p>
                <p class="card-meta">审核：{{ auditText(item.auditStatus) }} <span v-if="item.rejectReason">· {{ item.rejectReason }}</span></p>
                <p class="card-desc">{{ item.description || '暂无商品描述' }}</p>
              </div>
              <div class="card-bottom">
                <span class="price">¥{{ item.price }}</span>
                <button class="link" @click="edit(item)">编辑</button>
              </div>
              <div class="cta-row compact">
                <button class="btn pearl" :disabled="item.status==='SOLD'" @click="status(item.id, 'OFF_SALE')">下架</button>
                <button class="btn pearl" :disabled="item.status==='SOLD' || item.auditStatus!=='APPROVED'" @click="status(item.id, 'ON_SALE')">上架</button>
              </div>
            </article>
          </div>
        </div>

        <div v-if="tab==='favorites'">
          <div v-if="!favorites.length" class="empty">你还没有收藏商品</div>
          <div v-else class="utility-grid">
            <article v-for="item in favorites" :key="item.id" class="product-card">
              <img class="cover product-shadow" :src="image(item.imageUrl)" alt="" @error="fallbackImage">
              <h3 class="card-title">{{ item.title }}</h3>
              <p class="card-meta">{{ item.categoryName }} · {{ item.sellerName }}</p>
              <div class="card-bottom">
                <span class="price">¥{{ item.price }}</span>
                <button class="link" @click="unfav(item.id)">取消收藏</button>
              </div>
            </article>
          </div>
        </div>

        <div v-if="tab==='orders'">
          <div v-if="!orders.length" class="empty">你还没有订单</div>
          <div v-else class="table-wrap">
            <table class="table">
              <thead>
                <tr><th>订单号</th><th>商品</th><th>买家</th><th>卖家</th><th>金额</th><th>状态</th><th>操作</th></tr>
              </thead>
              <tbody>
                <tr v-for="o in orders" :key="o.id">
                  <td>{{ o.orderNo }}</td>
                  <td>{{ o.productTitle }}</td>
                  <td>{{ o.buyerName }}</td>
                  <td>{{ o.sellerName }}</td>
                  <td>¥{{ o.price }}</td>
                  <td><span class="badge">{{ orderText(o.status) }}</span></td>
                  <td>
                    <router-link class="link" :to="'/orders/' + o.id">查看</router-link>
                    <button class="link" v-if="o.status==='PENDING_CONFIRM'" @click="complete(o.id)">确认完成</button>
                    <button class="link" v-if="o.status==='PENDING_CONFIRM'" @click="cancel(o.id)">取消订单</button>
                    <button class="link" v-if="o.status==='DONE'" @click="review(o)">评价</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </section>

    <div v-if="editing" class="modal-mask" @click.self="editing=null">
      <div class="modal"><div class="modal-body">
        <p class="eyebrow">编辑商品信息</p>
        <h2 class="section-title">编辑商品信息</h2>
        <form class="form" @submit.prevent="save">
          <div class="form-grid">
            <input v-model.trim="editing.title" placeholder="商品标题" required>
            <select v-model="editing.categoryId" required>
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-grid">
            <select v-model="editing.quality">
              <option>全新</option><option>九成新</option><option>八成新</option><option>七成新</option><option>其他</option>
            </select>
            <input v-model.number="editing.price" type="number" step="0.01" min="0.01" required>
          </div>
          <textarea v-model.trim="editing.description" rows="5"></textarea>
          <div class="cta-row">
            <button class="btn" type="submit">保存</button>
            <button class="btn secondary" type="button" @click="editing=null">关闭</button>
          </div>
        </form>
      </div></div>
    </div>

    <div v-if="reviewing" class="modal-mask" @click.self="reviewing=null">
      <div class="modal"><div class="modal-body">
        <h2 class="section-title">提交评价</h2>
        <form class="form" @submit.prevent="submitReview">
          <select v-model.number="reviewForm.rating">
            <option :value="5">5 分</option>
            <option :value="4">4 分</option>
            <option :value="3">3 分</option>
            <option :value="2">2 分</option>
            <option :value="1">1 分</option>
          </select>
          <textarea v-model.trim="reviewForm.content" placeholder="评价内容"></textarea>
          <div class="cta-row">
            <button class="btn" type="submit">提交评价</button>
            <button class="btn secondary" type="button" @click="reviewing=null">取消</button>
          </div>
        </form>
      </div></div>
    </div>

    <div v-if="toast.text" class="toast" :class="{ error: toast.type === 'error' }">{{ toast.text }}</div>
  </section>
</template>

<script>
import { cancelOrder, completeOrder, createReview, listCategories, listFavorites, me, myOrders, myProducts, removeFavorite, signImage, submitVerify, updateMe, updateProduct, updateProductStatus } from '../api'
import { API_ORIGIN } from '../api/request'
import { applyImageFallback, normalizeImageKey, PRODUCT_IMAGE_FALLBACK, resolveImageUrl } from '../utils/display'

export default {
  data () {
    return {
      tab: 'profile',
      categories: [],
      profile: {},
      verify: { realName: '', campusNo: '', phone: '' },
      products: [],
      favorites: [],
      orders: [],
      signedImages: {},
      editing: null,
      reviewing: null,
      reviewForm: { rating: 5, content: '' },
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
    await this.loadProfile()
    await this.load()
  },
  methods: {
    async loadProfile () {
      this.profile = await me()
      this.verify = { realName: this.profile.realName || '', campusNo: this.profile.campusNo || '', phone: this.profile.phone || '' }
    },
    async load () {
      try {
        if (this.tab === 'profile') await this.loadProfile()
        if (this.tab === 'products') {
          this.products = await myProducts()
          this.products.forEach(i => this.ensureImage(i.imageUrl))
        }
        if (this.tab === 'favorites') {
          this.favorites = await listFavorites()
          this.favorites.forEach(i => this.ensureImage(i.imageUrl))
        }
        if (this.tab === 'orders') this.orders = await myOrders()
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    image (url) {
      return resolveImageUrl(url, PRODUCT_IMAGE_FALLBACK)
    },
    fallbackImage (event) {
      applyImageFallback(event)
    },
    async ensureImage (objectName) {
      const key = normalizeImageKey(objectName)
      if (!key || this.signedImages[key]) return
      try {
        const url = await signImage(key)
        this.$set(this.signedImages, key, url.startsWith('/') ? API_ORIGIN + url : url)
      } catch (error) {
        this.$set(this.signedImages, key, '')
      }
    },
    async saveProfile () {
      await updateMe(this.profile)
      this.notice('资料已保存')
      await this.loadProfile()
    },
    async submitRealName () {
      await submitVerify(this.verify)
      this.notice('实名信息已提交')
      await this.loadProfile()
    },
    edit (item) {
      this.editing = { ...item }
    },
    async save () {
      await updateProduct(this.editing.id, this.editing)
      this.notice('商品已更新')
      this.editing = null
      await this.load()
    },
    async status (id, status) {
      await updateProductStatus(id, status)
      this.notice('商品状态已更新')
      await this.load()
    },
    async unfav (id) {
      await removeFavorite(id)
      this.notice('已取消收藏')
      await this.load()
    },
    async complete (id) {
      await completeOrder(id)
      this.notice('订单已完成')
      await this.load()
    },
    async cancel (id) {
      const reason = window.prompt('请输入取消原因', '不想继续交易了') || ''
      await cancelOrder(id, reason)
      this.notice('订单已取消')
      await this.load()
    },
    review (order) {
      this.reviewing = order
      this.reviewForm = { rating: 5, content: '' }
    },
    reviewTargetUserId (order) {
      return String(this.profile.id) === String(order.buyerId) ? order.sellerId : order.buyerId
    },
    async submitReview () {
      const targetUserId = this.reviewTargetUserId(this.reviewing)
      await createReview({
        orderId: this.reviewing.id,
        toUserId: targetUserId,
        rating: this.reviewForm.rating,
        content: this.reviewForm.content
      })
      this.notice('评价已提交')
      this.reviewing = null
    },
    verifyText (s) {
      return { APPROVED: '已通过', PENDING: '待审核', REJECTED: '已拒绝' }[s] || s
    },
    statusText (s) {
      return { PENDING: '待审核', ON_SALE: '在售', OFF_SALE: '已下架', RESERVED: '预留中', SOLD: '已售出', REJECTED: '已驳回' }[s] || s
    },
    auditText (s) {
      return { APPROVED: '已通过', PENDING: '待审核', REJECTED: '已驳回' }[s] || s
    },
    orderText (s) {
      return { PENDING_CONFIRM: '待确认', DONE: '已完成', CANCELLED: '已取消' }[s] || s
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
.compact { margin-top: 0; }
.profile-card { max-width: 860px; }
.verify-form { margin-top: 28px; }
</style>
