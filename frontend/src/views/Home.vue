<template>
  <section class="page-shell home-page">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">首页</h1>
        <div class="subbar-actions">
          <router-link v-if="!loggedIn" class="btn" to="/login">登录</router-link>
          <router-link v-else class="link hide-mobile" to="/mine">个人中心</router-link>
          <router-link v-if="loggedIn" class="btn" to="/market">去逛市场</router-link>
          <router-link v-else class="btn secondary" to="/login">去登录</router-link>
        </div>
      </div>
    </div>

    <section class="tile parchment home-showcase">
      <div class="tile-inner hero home-hero">
        <div class="home-copy">
          <p class="eyebrow">校园闲置交易</p>
          <h2 class="hero-title">把闲置商品交给更需要的人</h2>
          <p class="lead">先看看推荐商品和公告。登录后可以收藏商品、发布闲置并管理订单。</p>
          <div class="cta-row">
            <router-link class="btn" to="/login">登录/注册</router-link>
            <router-link class="btn secondary" :to="loggedIn ? '/market' : '/login'">去逛市场</router-link>
          </div>
        </div>

        <div class="home-media">
          <div class="home-gallery">
            <article
              v-for="item in showcase"
              :key="item.slotNo + '-' + item.title"
              class="home-shot"
              :class="{ featured: item.slotNo === 1 }"
            >
              <img :src="image(item.imageUrl)" :alt="item.title" @error="fallbackImage">
              <div class="home-shot-meta">
                <strong>{{ item.title }}</strong>
                <span>{{ item.description || item.categoryName || '首页推荐位' }}</span>
              </div>
              <span v-if="item.sold" class="gallery-badge sold" data-status="已售">已售</span>
            </article>
          </div>
        </div>
      </div>
    </section>

    <section class="tile">
      <div class="tile-inner">
        <div class="section-heading">
          <div>
            <p class="eyebrow">常用功能</p>
            <h2 class="section-title">从这里开始</h2>
          </div>
        </div>

        <div class="utility-grid home-actions">
          <router-link class="utility-card" to="/login">
            <img class="action-image" :src="firstImage('showcase/backpack.png')" alt="" @error="fallbackImage">
            <h3 class="card-title">登录账号</h3>
            <p class="card-desc">登录后可发布商品、收藏商品并管理订单。</p>
          </router-link>
          <router-link class="utility-card" :to="loggedIn ? '/market' : '/login'">
            <img class="action-image" :src="firstImage('showcase/book-stack.png')" alt="" @error="fallbackImage">
            <h3 class="card-title">逛二手市场</h3>
            <p class="card-desc">可按分类、成色与价格条件筛选，快速定位所需商品。</p>
          </router-link>
          <router-link class="utility-card" :to="loggedIn ? '/publish' : '/login'">
            <img class="action-image" :src="firstImage('showcase/chair.png')" alt="" @error="fallbackImage">
            <h3 class="card-title">发布闲置</h3>
            <p class="card-desc">填写商品信息并上传图片，审核通过后即可上架。</p>
          </router-link>
        </div>
      </div>
    </section>

    <section class="tile parchment">
      <div class="tile-inner home-columns">
        <div>
          <div class="section-heading compact-heading">
            <div>
              <p class="eyebrow">{{ loggedIn ? '最新商品' : '精选推荐' }}</p>
              <h2 class="section-title">{{ loggedIn ? '近期上架' : '精选推荐' }}</h2>
            </div>
            <router-link v-if="loggedIn" class="link" to="/market">查看全部</router-link>
          </div>

          <div v-if="!loggedIn" class="preview-grid">
            <article v-for="item in showcase" :key="'preview-' + item.slotNo" class="preview-card">
              <img :src="image(item.imageUrl)" :alt="item.title" @error="fallbackImage">
              <div>
                <h3 class="card-title">{{ item.title }}</h3>
                <p class="card-desc">{{ item.description || '首页推荐位' }}</p>
              </div>
            </article>
          </div>
          <div v-else-if="loading" class="empty">正在加载首页内容...</div>
          <div v-else-if="!products.length" class="empty">暂无在售商品</div>
          <div v-else class="utility-grid">
            <article v-for="item in products" :key="item.id" class="product-card">
              <img class="cover product-shadow" :src="image(item.imageUrl)" alt="" @error="fallbackImage">
              <div>
                <h3 class="card-title">{{ item.title }}</h3>
                <p class="card-meta">{{ item.categoryName || '未分类' }} · {{ item.quality || '成色未知' }}</p>
              </div>
              <div class="card-bottom">
                <span class="price">{{ formatMoney(item.price) }}</span>
                <router-link class="link" to="/market">去看看</router-link>
              </div>
            </article>
          </div>
        </div>

        <aside class="utility-card notice-panel">
          <p class="eyebrow">公告</p>
          <h2 class="section-title">公告</h2>
          <div v-if="!loggedIn" class="notice-empty">登录后可以查看公告、审核结果和消息提醒。</div>
          <div v-else-if="!announcements.length" class="notice-empty">暂无公告</div>
          <article v-else v-for="item in announcements" :key="item.id" class="notice-item">
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-desc">{{ item.content }}</p>
          </article>
        </aside>
      </div>
    </section>

    <div v-if="toast.text" class="toast" :class="{ error: toast.type === 'error' }">{{ toast.text }}</div>
  </section>
</template>

<script>
import { homeShowcase, listAnnouncements, listProducts, signImage } from '../api'
import { applyImageFallback, formatMoney, normalizeImageKey, resolveImageUrl, PREVIEW_IMAGE_FALLBACK } from '../utils/display'

const FALLBACK_SHOWCASE = [
  { slotNo: 1, title: '教材与书籍', description: '图书、笔记、考研资料', imageUrl: 'showcase/book-stack.png' },
  { slotNo: 2, title: '数码设备', description: '电脑、平板、耳机', imageUrl: 'showcase/laptop.png' },
  { slotNo: 3, title: '宿舍家具', description: '椅子、桌子、收纳', imageUrl: 'showcase/chair.png' },
  { slotNo: 4, title: '背包与配件', description: '书包、收纳包、配件', imageUrl: 'showcase/backpack.png' }
]

export default {
  data () {
    return {
      loading: false,
      products: [],
      announcements: [],
      showcase: FALLBACK_SHOWCASE,
      signedImages: {},
      toast: { text: '', type: 'success' }
    }
  },
  computed: {
    loggedIn () {
      return Boolean(localStorage.getItem('token'))
    }
  },
  created () {
    this.loadShowcase()
    this.load()
  },
  methods: {
    formatMoney,
    image (url) {
      return resolveImageUrl(url, PREVIEW_IMAGE_FALLBACK)
    },
    firstImage (url) {
      return this.image(url)
    },
    fallbackImage (event) {
      applyImageFallback(event)
    },
    async loadShowcase () {
      try {
        const items = await homeShowcase()
        this.showcase = Array.isArray(items) && items.length ? items : FALLBACK_SHOWCASE
        this.showcase.forEach(item => this.ensureImage(item.imageUrl))
      } catch (error) {
        this.showcase = FALLBACK_SHOWCASE
        this.showcase.forEach(item => this.ensureImage(item.imageUrl))
      }
    },
    async load () {
      if (!this.loggedIn) {
        this.products = []
        this.announcements = []
        return
      }

      this.loading = true
      try {
        const [productData, announcements] = await Promise.all([
          listProducts({ status: 'ON_SALE', auditStatus: 'APPROVED', page: 1, size: 4 }),
          listAnnouncements()
        ])
        this.products = productData.rows || []
        this.announcements = (announcements || []).slice(0, 3)
        this.products.forEach(item => this.ensureImage(item.imageUrl))
      } catch (error) {
        this.notice(error.message, 'error')
      } finally {
        this.loading = false
      }
    },
    async ensureImage (objectName) {
      const key = normalizeImageKey(objectName)
      if (!key || this.signedImages[key]) {
        return
      }
      try {
        const url = await signImage(key)
        this.$set(this.signedImages, key, resolveImageUrl(url))
      } catch (error) {
        this.$set(this.signedImages, key, '')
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

<style scoped>
.home-hero {
  min-height: 560px;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(360px, 520px);
  align-items: center;
  gap: 44px;
}

.home-copy {
  max-width: 720px;
}

.home-media {
  display: grid;
  align-self: stretch;
}

.home-gallery {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 16px;
  align-self: stretch;
}

.home-shot {
  overflow: hidden;
  border-radius: 18px;
  background: #fff;
  box-shadow: rgba(0, 0, 0, .08) 0 16px 40px;
  display: grid;
}

.home-shot.featured {
  grid-row: span 2;
}

.home-shot img {
  width: 100%;
  aspect-ratio: 4 / 3;
  object-fit: cover;
  display: block;
}

.home-shot.featured img {
  aspect-ratio: 1 / 1.15;
}

.home-shot-meta {
  display: grid;
  gap: 4px;
  padding: 12px 14px 14px;
}

.home-shot-meta strong {
  font-size: 16px;
}

.home-shot-meta span {
  color: #7a7a7a;
  font-size: 13px;
}

.section-heading {
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 24px;
}

.home-actions {
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
}

.preview-grid,
.home-columns {
  display: grid;
  gap: 16px;
}

.home-columns {
  grid-template-columns: minmax(0, 1fr) minmax(280px, 360px);
  align-items: start;
}

.preview-grid {
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
}

.preview-card {
  overflow: hidden;
  border-radius: 16px;
  background: #fff;
  border: 1px solid #ececec;
}

.preview-card img {
  width: 100%;
  aspect-ratio: 4 / 3;
  object-fit: cover;
  display: block;
}

.preview-card div {
  padding: 12px 14px 14px;
}

.notice-panel {
  gap: 16px;
  position: sticky;
  top: 116px;
}

.notice-item {
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
}

.notice-empty {
  min-height: 120px;
  display: grid;
  place-items: center;
  color: #7a7a7a;
  font-size: 14px;
  text-align: center;
}

@media (max-width: 1068px) {
  .home-hero,
  .home-columns {
    grid-template-columns: 1fr;
  }

  .home-copy {
    text-align: center;
    margin: 0 auto;
  }

  .home-copy .cta-row {
    justify-content: center;
  }

  .notice-panel {
    position: static;
  }
}

@media (max-width: 833px) {
  .home-gallery,
  .home-actions,
  .preview-grid {
    grid-template-columns: 1fr;
  }

  .home-shot.featured {
    grid-row: auto;
  }

  .section-heading {
    align-items: start;
    flex-direction: column;
  }
}
</style>
