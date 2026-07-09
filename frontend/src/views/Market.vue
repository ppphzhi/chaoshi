<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">商品市场</h1>
        <div class="subbar-actions">
          <button class="link hide-mobile" @click="search">刷新</button>
          <router-link class="btn" to="/publish">发布商品</router-link>
        </div>
      </div>
    </div>

    <section class="tile parchment">
      <div class="tile-inner hero">
        <div>
          <p class="eyebrow">校园闲置交易</p>
          <h2 class="hero-title">快速找到合适的闲置商品</h2>
          <p class="lead">可以按分类、关键词、价格、新旧程度和排序筛选，快速找到合适商品。</p>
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
          <img :src="image('showcase/book-stack.png')" alt="">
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
            <img class="cover product-shadow" :src="image(item.imageUrl)" alt="" @error="fallbackImage">
            <div>
              <h3 class="card-title">{{ item.title }}</h3>
              <p class="card-meta">{{ item.categoryName || '未分类' }} · {{ item.quality || '成色未知' }} · {{ item.sellerName || '匿名卖家' }}</p>
              <p class="card-desc">{{ item.description || '卖家尚未填写商品描述。' }}</p>
            </div>
            <div class="card-bottom">
              <span class="price">{{ formatMoney(item.price) }}</span>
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
            <img :src="image(detail.imageUrl)" alt="" @error="fallbackImage">
          </div>
          <div>
            <p class="eyebrow">{{ detail.categoryName }} · {{ detail.sellerName }}</p>
            <h2 class="section-title">{{ detail.title }}</h2>
            <p class="lead">{{ formatMoney(detail.price) }}</p>
            <p class="body-copy">{{ detail.description || '暂无商品描述。' }}</p>
            <p class="card-meta">成色：{{ detail.quality || '-' }} · 原价：¥{{ detail.originalPrice || '-' }}</p>
            <p class="card-meta">地点：{{ detail.tradePlace || '-' }} · 方式：{{ detail.tradeMethod || '线下当面交易' }}</p>
            <div class="cta-row">
              <button class="btn" @click="buy(detail.id)">预定商品</button>
              <button class="btn secondary" @click="toggleFavorite(detail)">{{ detail.isFavorite ? '取消收藏' : '收藏' }}</button>
              <button class="btn secondary" @click="openReport(detail)">举报</button>
              <button class="link" @click="detail=null">关闭</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="reporting" class="modal-mask" @click.self="reporting=null">
      <div class="modal">
        <div class="modal-body">
          <p class="eyebrow">举报商品</p>
          <h2 class="section-title">举报商品</h2>
          <p class="card-meta">{{ reporting.title }}</p>
          <form class="form" @submit.prevent="submitReport">
            <select v-model="reportForm.type" required>
              <option v-for="option in reportTypes" :key="option" :value="option">{{ option }}</option>
            </select>
            <textarea v-model.trim="reportForm.content" placeholder="请说明举报原因和具体情况" required></textarea>
            <div class="cta-row">
              <button class="btn" type="submit">提交举报</button>
              <button class="btn secondary" type="button" @click="reporting=null">取消</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <div v-if="toast.text" class="toast" :class="{ error: toast.type === 'error' }">{{ toast.text }}</div>
  </section>
</template>

<script>
import { addFavorite, createOrder, createReport, listCategories, listFavorites, listProducts, productDetail, removeFavorite, signImage } from '../api'
import { API_ORIGIN } from '../api/request'
import { applyImageFallback, formatMoney, normalizeImageKey, PREVIEW_IMAGE_FALLBACK, resolveImageUrl } from '../utils/display'

export default {
  data () {
    return {
      categories: [],
      products: [],
      total: 0,
      loading: false,
      detail: null,
      reporting: null,
      signedImages: {},
      favoriteIds: [],
      reportForm: { type: '违规商品', content: '' },
      reportTypes: ['违规商品', '虚假信息', '价格异常', '联系骚扰', '其他问题'],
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
    loggedIn () {
      return Boolean(localStorage.getItem('token'))
    },
    totalPage () {
      return Math.max(1, Math.ceil(this.total / this.query.size))
    }
  },
  created () {
    this.init()
  },
  methods: {
    formatMoney,
    fallbackImage (event) {
      applyImageFallback(event)
    },
    async init () {
      try {
        this.categories = await listCategories()
      } catch (e) {
        this.categories = []
        this.notice('分类加载失败，页面仍可继续浏览', 'error')
      }
      this.ensureImage('showcase/book-stack.png')
      if (this.loggedIn) {
        await this.loadFavoriteIds()
      } else {
        this.favoriteIds = []
      }
      await this.load()
    },
    async loadFavoriteIds () {
      try {
        const favorites = await listFavorites()
        this.favoriteIds = (favorites || []).map(item => item.id)
        if (this.detail) this.$set(this.detail, 'isFavorite', this.favoriteIds.includes(this.detail.id))
      } catch (e) {
        this.favoriteIds = []
      }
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
        this.$set(this.detail, 'isFavorite', this.favoriteIds.includes(this.detail.id))
        this.ensureImage(this.detail.imageUrl)
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    image (url) {
      return resolveImageUrl(url, PREVIEW_IMAGE_FALLBACK)
    },
    async ensureImage (objectName) {
      const key = normalizeImageKey(objectName)
      if (!key || this.signedImages[key]) return
      try {
        const url = await signImage(key)
        this.$set(this.signedImages, key, url.startsWith('/') ? API_ORIGIN + url : url)
      } catch (e) {
        this.$set(this.signedImages, key, '')
      }
    },
    async toggleFavorite (item) {
      if (!this.loggedIn) {
        this.notice('请先登录后再收藏', 'error')
        return
      }
      try {
        if (item.isFavorite) {
          await removeFavorite(item.id)
          this.$set(item, 'isFavorite', false)
          this.favoriteIds = this.favoriteIds.filter(id => id !== item.id)
          this.notice('已取消收藏')
        } else {
          await addFavorite(item.id)
          this.$set(item, 'isFavorite', true)
          if (!this.favoriteIds.includes(item.id)) this.favoriteIds = this.favoriteIds.concat(item.id)
          this.notice('收藏成功')
        }
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    async buy (id) {
      try {
        await createOrder(id)
        this.notice('预定成功，请线下当面交易后确认')
        this.detail = null
        await this.load()
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    openReport (item) {
      this.reporting = { ...item }
      this.reportForm = { type: '违规商品', content: '' }
    },
    async submitReport () {
      try {
        await createReport({
          targetId: this.reporting.id,
          targetType: 'PRODUCT',
          type: this.reportForm.type,
          content: this.reportForm.content
        })
        this.notice('举报已提交')
        this.reporting = null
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
