<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">商品市场</h1>
        <div class="subbar-actions">
          <button class="link hide-mobile" @click="search">刷新</button>
          <router-link class="btn" to="/publish">发布</router-link>
        </div>
      </div>
    </div>

    <section class="tile parchment">
      <div class="tile-inner hero">
        <div>
          <p class="eyebrow">Second-hand for campus</p>
          <h2 class="hero-title">把闲置物品放回流动里。</h2>
          <p class="lead">支持分类、关键词、价格、新旧程度和排序筛选，适配电脑端与手机端浏览。</p>
          <div class="search-panel">
            <input v-model.trim="query.keyword" placeholder="搜索商品名称或描述" @keyup.enter="search">
            <select v-model="query.categoryId">
              <option value="">全部分类</option>
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
            <select v-model="query.quality">
              <option value="">全部成色</option>
              <option>全新</option>
              <option>九成新</option>
              <option>八成新</option>
              <option>七成新</option>
            </select>
            <select v-model="query.sort">
              <option value="">最新发布</option>
              <option value="priceAsc">价格升序</option>
              <option value="priceDesc">价格降序</option>
            </select>
            <input v-model.number="query.minPrice" type="number" min="0" placeholder="最低价">
            <input v-model.number="query.maxPrice" type="number" min="0" placeholder="最高价">
            <select v-model.number="query.size" @change="search">
              <option :value="8">每页 8 个</option>
              <option :value="12">每页 12 个</option>
              <option :value="20">每页 20 个</option>
            </select>
            <button class="btn" @click="search">查询</button>
          </div>
        </div>
        <div class="hero-visual">
          <img src="https://dummyimage.com/900x675/fafafc/1d1d1f&text=Campus+Market" alt="">
        </div>
      </div>
    </section>

    <section class="tile">
      <div class="tile-inner">
        <h2 class="section-title">在售商品</h2>
        <div v-if="loading" class="empty">正在加载商品...</div>
        <div v-else-if="!products.length" class="empty">暂无符合条件的商品</div>
        <div v-else class="utility-grid">
          <article v-for="item in products" :key="item.id" class="product-card">
            <img class="cover product-shadow" :src="image(item.imageUrl)" alt="">
            <div>
              <h3 class="card-title">{{ item.title }}</h3>
              <p class="card-meta">{{ item.categoryName || '未分类' }} · {{ item.quality || '成色未填' }} · {{ item.sellerName || '匿名卖家' }}</p>
              <p class="card-desc">{{ item.description || '卖家还没有填写商品描述。' }}</p>
            </div>
            <div class="card-bottom">
              <span class="price">￥{{ item.price }}</span>
              <button class="link" @click="openDetail(item)">查看详情</button>
            </div>
          </article>
        </div>
        <div class="pager" v-if="total > query.size">
          <button class="btn secondary" :disabled="query.page === 1" @click="turn(-1)">上一页</button>
          <span>第 {{ query.page }} 页 / 共 {{ totalPage }} 页</span>
          <button class="btn secondary" :disabled="query.page >= totalPage" @click="turn(1)">下一页</button>
        </div>
      </div>
    </section>

    <div v-if="detail" class="modal-mask" @click.self="detail=null">
      <div class="modal">
        <div class="modal-body detail-layout">
          <div class="product-visual">
            <img :src="image(detail.imageUrl)" alt="">
          </div>
          <div>
            <p class="eyebrow">{{ detail.categoryName }} · {{ detail.sellerName }}</p>
            <h2 class="section-title">{{ detail.title }}</h2>
            <p class="lead">￥{{ detail.price }}</p>
            <p class="body-copy">{{ detail.description || '暂无描述' }}</p>
            <p class="card-meta">成色：{{ detail.quality || '-' }} · 原价：￥{{ detail.originalPrice || '-' }}</p>
            <p class="card-meta">地点：{{ detail.tradePlace || '-' }} · 方式：{{ detail.tradeMethod || '线下当面交易' }}</p>
            <div class="cta-row">
              <button class="btn" @click="buy(detail.id)">预定商品</button>
              <button class="btn secondary" @click="fav(detail.id)">收藏</button>
              <button class="btn secondary" @click="report(detail)">举报</button>
              <button class="link" @click="detail=null">关闭</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="toast.text" class="toast" :class="{ error: toast.type === 'error' }">{{ toast.text }}</div>
  </section>
</template>

<script>
import { addFavorite, createOrder, createReport, listCategories, listProducts, productDetail, signImage } from '../api'

export default {
  data () {
    return {
      categories: [],
      products: [],
      total: 0,
      loading: false,
      detail: null,
      signedImages: {},
      toast: { text: '', type: 'success' },
      query: {
        keyword: '',
        categoryId: '',
        status: 'ON_SALE',
        auditStatus: 'APPROVED',
        quality: '',
        minPrice: '',
        maxPrice: '',
        sort: '',
        page: 1,
        size: 12
      }
    }
  },
  computed: {
    totalPage () {
      return Math.max(1, Math.ceil(this.total / this.query.size))
    }
  },
  created () {
    this.init()
  },
  methods: {
    async init () {
      this.categories = await listCategories()
      await this.load()
    },
    async search () {
      this.query.page = 1
      await this.load()
    },
    async load () {
      this.loading = true
      try {
        const params = {
          ...this.query,
          categoryId: this.query.categoryId || undefined,
          quality: this.query.quality || undefined,
          minPrice: this.query.minPrice || undefined,
          maxPrice: this.query.maxPrice || undefined,
          sort: this.query.sort || undefined
        }
        const data = await listProducts(params)
        this.products = data.rows || []
        this.total = data.total || 0
        this.products.forEach(item => this.ensureImage(item.imageUrl))
      } catch (e) {
        this.notice(e.message, 'error')
      } finally {
        this.loading = false
      }
    },
    async turn (step) {
      this.query.page += step
      await this.load()
    },
    async openDetail (item) {
      try {
        this.detail = await productDetail(item.id)
        this.ensureImage(this.detail.imageUrl)
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    image (url) {
      if (!url) return 'https://dummyimage.com/700x700/f5f5f7/1d1d1f&text=Item'
      if (url.startsWith('http')) return url
      if (url.startsWith('/uploads/')) return `http://localhost:8080${url}`
      return this.signedImages[url] || 'https://dummyimage.com/700x700/f5f5f7/1d1d1f&text=Loading'
    },
    async ensureImage (objectName) {
      if (!objectName || objectName.startsWith('http') || objectName.startsWith('/uploads/') || this.signedImages[objectName]) return
      try {
        const url = await signImage(objectName)
        this.$set(this.signedImages, objectName, url.startsWith('/') ? `http://localhost:8080${url}` : url)
      } catch (e) {
        this.$set(this.signedImages, objectName, 'https://dummyimage.com/700x700/f5f5f7/1d1d1f&text=Image')
      }
    },
    async fav (id) {
      try {
        await addFavorite(id)
        this.notice('收藏成功')
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    async buy (id) {
      try {
        await createOrder(id)
        this.notice('预定成功，请线下当面交易后确认完成')
        this.detail = null
        await this.load()
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    async report (item) {
      try {
        await createReport({ targetId: item.id, targetType: 'PRODUCT', type: '违规商品', content: '用户在商品详情页发起举报' })
        this.notice('举报已提交')
      } catch (e) {
        this.notice(e.message, 'error')
      }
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
