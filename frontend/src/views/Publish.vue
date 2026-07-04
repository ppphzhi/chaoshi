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
          <p class="eyebrow">Create a listing</p>
          <h2 class="hero-title">清晰描述，比复杂功能更有用。</h2>
          <p class="lead">填写标题、分类、价格和图片。移动端会自动改为单列，发布时不挤不乱。</p>
        </div>
        <aside class="product-card preview-card">
          <img class="cover product-shadow" :src="image(form.imageUrl)" alt="">
          <h3 class="card-title">{{ form.title || '商品标题预览' }}</h3>
          <p class="card-meta">{{ categoryName || '商品分类' }}</p>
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
          <input v-model.number="form.price" type="number" step="0.01" min="0.01" placeholder="价格，例如 39.90" required>
          <textarea v-model.trim="form.description" rows="6" placeholder="描述成色、购买时间、配件、交易地点等信息"></textarea>
          <label class="upload-chip">
            <input type="file" accept="image/*" @change="upload">
            <span>{{ uploading ? '图片上传中...' : '选择商品图片' }}</span>
          </label>
          <div class="cta-row">
            <button class="btn" type="submit" :disabled="saving || uploading">{{ saving ? '发布中...' : '确认发布' }}</button>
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
      toast: { text: '', type: 'success' },
      form: {
        title: '',
        categoryId: '',
        price: '',
        description: '',
        imageUrl: ''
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
      return url ? `http://localhost:8080${url}` : 'https://dummyimage.com/700x700/f5f5f7/1d1d1f&text=Preview'
    },
    async upload (event) {
      const file = event.target.files[0]
      if (!file) return
      const data = new FormData()
      data.append('file', file)
      this.uploading = true
      try {
        this.form.imageUrl = await uploadImage(data)
        this.notice('图片上传成功')
      } catch (e) {
        this.notice(e.message, 'error')
      } finally {
        this.uploading = false
      }
    },
    async submit () {
      if (!this.form.title || !this.form.categoryId || !this.form.price) {
        this.notice('请填写标题、分类和价格', 'error')
        return
      }
      this.saving = true
      try {
        await createProduct(this.form)
        this.notice('发布成功')
        setTimeout(() => this.$router.push('/mine'), 600)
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
  max-width: 840px;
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
}

.upload-chip input {
  display: none;
}

@media (max-width: 1068px) {
  .preview-card {
    margin: 0 auto;
  }
}
</style>
