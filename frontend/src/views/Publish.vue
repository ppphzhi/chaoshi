<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">发布商品</h1>
        <div class="subbar-actions">
          <button class="btn" :disabled="saving || uploading" @click="submit">发布</button>
        </div>
      </div>
    </div>

    <section class="tile">
      <div class="tile-inner hero">
        <div>
          <p class="eyebrow">发布商品</p>
          <h2 class="hero-title">发布闲置商品</h2>
          <p class="lead">把商品信息和图片填好后直接提交，审核通过就会在市场里展示。</p>
        </div>
        <aside class="product-card preview-card">
          <img class="cover product-shadow" :src="image(form.imageUrl)" alt="" @error="fallbackImage">
          <h3 class="card-title">{{ form.title || '商品标题' }}</h3>
          <p class="card-meta">{{ categoryName || '未分类' }} · {{ form.quality || '成色' }}</p>
          <p class="card-desc">{{ form.description || '商品简介将在此展示。' }}</p>
          <div class="card-bottom">
            <span class="price">¥{{ form.price || '0.00' }}</span>
          </div>
        </aside>
      </div>
    </section>

    <section class="tile parchment">
      <div class="tile-inner form-section">
        <h2 class="section-title">商品信息</h2>
        <form class="form" @submit.prevent="submit">
          <div class="form-grid">
            <input v-model.trim="form.title" placeholder="商品名称" required>
            <select v-model="form.categoryId" required>
              <option value="">请选择分类</option>
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-grid">
            <select v-model="form.quality" required>
              <option value="">请选择成色</option>
              <option>全新</option>
              <option>九成新</option>
              <option>八成新</option>
              <option>七成新</option>
              <option>其他</option>
            </select>
            <input v-model.number="form.originalPrice" type="number" step="0.01" min="0" placeholder="原价">
          </div>
          <div class="form-grid">
            <input v-model.number="form.price" type="number" step="0.01" min="0.01" placeholder="售价，例如 39.90" required>
            <input v-model.trim="form.tradePlace" placeholder="交易地点，例如图书馆自习区">
          </div>
          <select v-model="form.tradeMethod">
            <option value="当面交易">当面交易</option>
            <option value="快递">快递</option>
            <option value="均可">均可</option>
          </select>
          <textarea v-model.trim="form.description" rows="6" placeholder="请说明商品的使用情况、外观状况、瑕疵和附件。"></textarea>

          <label class="upload-chip">
            <input type="file" accept=".jpg,.jpeg,.png,.webp" multiple @change="upload">
            <span>{{ uploading ? '上传中...' : '选择图片，支持 JPG/PNG/WebP 格式，单张不超过 5MB。' }}</span>
          </label>
          <div v-if="images.length" class="image-strip">
            <div v-for="(img, index) in images" :key="img.objectName" class="thumb">
              <img :src="img.url" alt="" @error="fallbackImage">
              <button type="button" class="link motion-delete" @click="removeImage(index)">删除</button>
            </div>
          </div>

          <div class="cta-row">
            <button class="btn" type="submit" :disabled="saving || uploading">{{ saving ? '提交中...' : '发布商品' }}</button>
            <router-link class="btn secondary" to="/market">返回市场</router-link>
          </div>
        </form>
      </div>
    </section>

    <div v-if="toast.text" class="toast" :class="{ error: toast.type === 'error' }">{{ toast.text }}</div>
  </section>
</template>

<script>
import { createProduct, listCategories, uploadImage } from '../api'
import { applyImageFallback, normalizeImageKey, PREVIEW_IMAGE_FALLBACK } from '../utils/display'

export default {
  data () {
    return {
      categories: [],
      uploading: false,
      saving: false,
      images: [],
      toast: { text: '', type: 'success' },
      form: {
        title: '',
        categoryId: '',
        quality: '',
        originalPrice: '',
        price: '',
        tradePlace: '',
        tradeMethod: '当面交易',
        description: '',
        imageUrl: '',
        imageUrls: ''
      }
    }
  },
  computed: {
    categoryName () {
      const item = this.categories.find(c => String(c.id) === String(this.form.categoryId))
      return item ? item.name : ''
    }
  },
  async created () {
    this.categories = await listCategories()
  },
  methods: {
    image (url) {
      if (!url) return PREVIEW_IMAGE_FALLBACK
      const item = this.images.find(i => i.objectName === url)
      if (item) return item.url
      if (url.startsWith('http')) return url
      const key = normalizeImageKey(url)
      return this.images.find(i => i.objectName === key)?.url || PREVIEW_IMAGE_FALLBACK
    },
    fallbackImage (event) {
      applyImageFallback(event)
    },
    async upload (event) {
      const files = Array.from(event.target.files || [])
      if (!files.length) return
      this.uploading = true
      try {
        for (const file of files) {
          if (!/\.(jpe?g|png|webp)$/i.test(file.name)) {
            this.notice('只支持 jpg/png/webp 图片', 'error')
            continue
          }
          if (file.size > 5 * 1024 * 1024) {
            this.notice('图片不能超过 5MB', 'error')
            continue
          }
          const data = new FormData()
          data.append('file', file)
          const result = await uploadImage(data, { scene: 'goods' })
          const objectName = result.objectName || result
          const url = result.viewUrl || ''
          this.images.push({ objectName, url })
        }
        this.syncImages()
        this.notice('图片上传完成')
      } catch (e) {
        this.notice(e.message, 'error')
      } finally {
        this.uploading = false
        event.target.value = ''
      }
    },
    removeImage (index) {
      this.images.splice(index, 1)
      this.syncImages()
    },
    syncImages () {
      this.form.imageUrls = this.images.map(i => i.objectName).join(',')
      this.form.imageUrl = this.images[0] ? this.images[0].objectName : ''
    },
    async submit () {
      if (!this.form.title || !this.form.categoryId || !this.form.quality || !this.form.price) {
        this.notice('请先填写完整的商品信息', 'error')
        return
      }
      this.saving = true
      try {
        await createProduct(this.form)
        this.notice('商品已提交审核')
        setTimeout(() => this.$router.push('/mine'), 700)
      } catch (e) {
        this.notice(e.message, 'error')
      } finally {
        this.saving = false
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
.preview-card {
  max-width: 420px;
  margin-left: auto;
}

.form-section {
  max-width: 860px;
}

.upload-chip {
  min-height: 64px;
  display: grid;
  place-items: center;
  border: 1px solid #e0e0e0;
  border-radius: 18px;
  color: #0066cc;
  background: #ffffff;
  cursor: pointer;
  text-align: center;
  padding: 12px;
}

.upload-chip input {
  display: none;
}

.image-strip {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(110px, 1fr));
  gap: 12px;
}

.thumb {
  border: 1px solid #e0e0e0;
  border-radius: 18px;
  padding: 8px;
  background: #ffffff;
}

.thumb img {
  width: 100%;
  aspect-ratio: 1 / 1;
  object-fit: cover;
  border-radius: 8px;
}

@media (max-width: 1068px) {
  .preview-card {
    margin: 0 auto;
  }
}
</style>
