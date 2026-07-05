<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">发布商品</h1>
        <div class="subbar-actions">
          <button class="btn" :disabled="saving || uploading" @click="submit">提交审核</button>
        </div>
      </div>
    </div>

    <section class="tile">
      <div class="tile-inner hero">
        <div>
          <p class="eyebrow">Create a listing</p>
          <h2 class="hero-title">发布前先提交审核。</h2>
          <p class="lead">填写商品名称、成色、原价、售价、交易地点和交易方式。图片会保存到私有 OSS，并由后端生成临时访问链接。</p>
        </div>
        <aside class="product-card preview-card">
          <img class="cover product-shadow" :src="image(form.imageUrl)" alt="">
          <h3 class="card-title">{{ form.title || '商品标题预览' }}</h3>
          <p class="card-meta">{{ categoryName || '商品分类' }} · {{ form.quality || '成色' }}</p>
          <p class="card-desc">{{ form.description || '商品描述会展示在这里。' }}</p>
          <div class="card-bottom">
            <span class="price">￥{{ form.price || '0.00' }}</span>
          </div>
        </aside>
      </div>
    </section>

    <section class="tile parchment">
      <div class="tile-inner form-section">
        <h2 class="section-title">商品信息</h2>
        <form class="form" @submit.prevent="submit">
          <div class="form-grid">
            <input v-model.trim="form.title" placeholder="商品标题" required>
            <select v-model="form.categoryId" required>
              <option value="">选择分类</option>
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-grid">
            <select v-model="form.quality" required>
              <option value="">选择成色</option>
              <option>全新</option>
              <option>九成新</option>
              <option>八成新</option>
              <option>七成新</option>
              <option>六成新及以下</option>
            </select>
            <input v-model.number="form.originalPrice" type="number" step="0.01" min="0" placeholder="原价">
          </div>
          <div class="form-grid">
            <input v-model.number="form.price" type="number" step="0.01" min="0.01" placeholder="售价，例如 39.90" required>
            <input v-model.trim="form.tradePlace" placeholder="交易地点，例如 图书馆门口">
          </div>
          <select v-model="form.tradeMethod">
            <option value="线下当面交易">线下当面交易</option>
            <option value="校内自提">校内自提</option>
            <option value="宿舍楼下交接">宿舍楼下交接</option>
          </select>
          <textarea v-model.trim="form.description" rows="6" placeholder="描述成色、购买时间、配件、交易地点等信息"></textarea>

          <label class="upload-chip">
            <input type="file" accept=".jpg,.jpeg,.png,.webp" multiple @change="upload">
            <span>{{ uploading ? '图片上传中...' : '选择商品图片（jpg/png/webp，单张不超过5MB）' }}</span>
          </label>
          <div v-if="images.length" class="image-strip">
            <div v-for="(img, index) in images" :key="img.objectName" class="thumb">
              <img :src="img.url" alt="">
              <button type="button" class="link motion-delete" @click="removeImage(index)">删除</button>
            </div>
          </div>

          <div class="cta-row">
            <button class="btn" type="submit" :disabled="saving || uploading">{{ saving ? '提交中...' : '提交审核' }}</button>
            <router-link class="btn secondary" to="/">返回市场</router-link>
          </div>
        </form>
      </div>
    </section>

    <div v-if="toast.text" class="toast" :class="{ error: toast.type === 'error' }">{{ toast.text }}</div>
  </section>
</template>

<script>
import { createProduct, listCategories, uploadImage } from '../api'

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
        tradeMethod: '线下当面交易',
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
      if (!url) return 'https://dummyimage.com/700x700/f5f5f7/1d1d1f&text=Preview'
      const item = this.images.find(i => i.objectName === url)
      if (item) return item.url
      return url.startsWith('http') ? url : `http://localhost:8080/uploads/${url}`
    },
    async upload (event) {
      const files = Array.from(event.target.files || [])
      if (!files.length) return
      this.uploading = true
      try {
        for (const file of files) {
          if (!/\.(jpe?g|png|webp)$/i.test(file.name)) {
            this.notice('仅支持 jpg、png、webp 图片', 'error')
            continue
          }
          if (file.size > 5 * 1024 * 1024) {
            this.notice('单张图片不能超过5MB', 'error')
            continue
          }
          const data = new FormData()
          data.append('file', file)
          const result = await uploadImage(data, { scene: 'goods' })
          const objectName = result.objectName || result
          const url = result.viewUrl
            ? (result.viewUrl.startsWith('/') ? `http://localhost:8080${result.viewUrl}` : result.viewUrl)
            : `http://localhost:8080/uploads/${objectName}`
          this.images.push({ objectName, url })
        }
        this.syncImages()
        this.notice('图片上传成功')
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
        this.notice('请填写标题、分类、成色和售价', 'error')
        return
      }
      this.saving = true
      try {
        await createProduct(this.form)
        this.notice('提交成功，等待管理员审核')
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
