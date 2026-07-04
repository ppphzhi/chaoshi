<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">后台管理</h1>
        <div class="subbar-actions">
          <button class="link hide-mobile" @click="load">刷新</button>
          <button class="btn" @click="tab='stats'">统计</button>
        </div>
      </div>
    </div>

    <section class="tile dark">
      <div class="tile-inner hero center">
        <div>
          <p class="eyebrow">Admin console</p>
          <h2 class="hero-title">交易数据、分类和商品状态。</h2>
          <p class="lead">管理员页面保留工具效率，同时遵循简洁、克制的 Apple 式界面节奏。</p>
          <div class="tabs admin-tabs">
            <button class="btn" :class="{ secondary: tab !== 'stats' }" @click="tab='stats'">数据统计</button>
            <button class="btn" :class="{ secondary: tab !== 'categories' }" @click="tab='categories'">分类管理</button>
            <button class="btn" :class="{ secondary: tab !== 'products' }" @click="tab='products'">商品管理</button>
          </div>
        </div>
      </div>
    </section>

    <section v-if="tab==='stats'" class="tile parchment">
      <div class="tile-inner">
        <div class="summary-grid">
          <div class="utility-card summary">
            <p class="eyebrow">Orders</p>
            <strong>{{ statSummary.orderCount }}</strong>
            <span>成交订单</span>
          </div>
          <div class="utility-card summary">
            <p class="eyebrow">Amount</p>
            <strong>￥{{ statSummary.amount }}</strong>
            <span>成交金额</span>
          </div>
          <div class="utility-card summary">
            <p class="eyebrow">Hot</p>
            <strong>{{ statSummary.hotCount }}</strong>
            <span>热销商品</span>
          </div>
        </div>
        <div class="chart-grid">
          <div class="utility-card"><div ref="monthly" class="chart"></div></div>
          <div class="utility-card"><div ref="hot" class="chart"></div></div>
        </div>
      </div>
    </section>

    <section v-if="tab==='categories'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">分类管理</h2>
        <div class="search-panel category-panel">
          <input v-model.trim="category.name" placeholder="分类名称">
          <input v-model.number="category.sort" type="number" placeholder="排序">
          <select v-model="category.enabled">
            <option :value="true">启用</option>
            <option :value="false">停用</option>
          </select>
          <button class="btn" @click="addCategory">新增</button>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr><th>名称</th><th>排序</th><th>状态</th><th>操作</th></tr>
            </thead>
            <tbody>
              <tr v-for="c in categories" :key="c.id">
                <td><input v-model.trim="c.name"></td>
                <td><input v-model.number="c.sort" type="number"></td>
                <td>
                  <select v-model="c.enabled">
                    <option :value="true">启用</option>
                    <option :value="false">停用</option>
                  </select>
                </td>
                <td>
                  <button class="link" @click="saveCategory(c)">保存</button>
                  <button class="link" @click="delCategory(c.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <section v-if="tab==='products'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">商品管理</h2>
        <div class="search-panel">
          <input v-model.trim="query.keyword" placeholder="搜索商品">
          <select v-model="query.status">
            <option value="">全部状态</option>
            <option value="ON_SALE">在售</option>
            <option value="OFF_SALE">已下架</option>
            <option value="SOLD">已售出</option>
          </select>
          <select v-model.number="query.size">
            <option :value="12">每页 12 个</option>
            <option :value="24">每页 24 个</option>
            <option :value="50">每页 50 个</option>
          </select>
          <button class="btn" @click="searchProducts">查询</button>
        </div>
        <div v-if="!products.length" class="empty">暂无商品数据</div>
        <div v-else class="utility-grid">
          <article v-for="item in products" :key="item.id" class="product-card">
            <img class="cover product-shadow" :src="image(item.imageUrl)" alt="">
            <div>
              <h3 class="card-title">{{ item.title }}</h3>
              <p class="card-meta">{{ item.sellerName }} · {{ item.categoryName }} · <span class="badge">{{ statusText(item.status) }}</span></p>
              <p class="card-desc">{{ item.description || '暂无描述' }}</p>
            </div>
            <div class="card-bottom">
              <span class="price">￥{{ item.price }}</span>
              <button class="link" :disabled="item.status==='SOLD'" @click="productStatus(item.id, 'OFF_SALE')">下架</button>
            </div>
            <button class="btn pearl" :disabled="item.status==='SOLD'" @click="productStatus(item.id, 'ON_SALE')">恢复上架</button>
          </article>
        </div>
        <div class="pager" v-if="total > query.size">
          <button class="btn secondary" :disabled="query.page === 1" @click="turn(-1)">上一页</button>
          <span>第 {{ query.page }} 页 / 共 {{ totalPage }} 页</span>
          <button class="btn secondary" :disabled="query.page >= totalPage" @click="turn(1)">下一页</button>
        </div>
      </div>
    </section>

    <div v-if="toast.text" class="toast" :class="{ error: toast.type === 'error' }">{{ toast.text }}</div>
  </section>
</template>

<script>
import * as echarts from 'echarts'
import { adminAddCategory, adminCategories, adminDeleteCategory, adminProductStatus, adminStats, adminUpdateCategory, listProducts } from '../api'

export default {
  data () {
    return {
      tab: 'stats',
      categories: [],
      products: [],
      total: 0,
      stats: { monthly: [], hotProducts: [] },
      category: { name: '', sort: 0, enabled: true },
      query: { keyword: '', status: '', page: 1, size: 12 },
      toast: { text: '', type: 'success' }
    }
  },
  computed: {
    totalPage () {
      return Math.max(1, Math.ceil(this.total / this.query.size))
    },
    statSummary () {
      const orderCount = this.stats.monthly.reduce((sum, item) => sum + Number(item.count || 0), 0)
      const amount = this.stats.monthly.reduce((sum, item) => sum + Number(item.amount || 0), 0).toFixed(2)
      return { orderCount, amount, hotCount: this.stats.hotProducts.length }
    }
  },
  watch: {
    tab () {
      this.$nextTick(this.load)
    }
  },
  mounted () {
    this.load()
  },
  methods: {
    async load () {
      if (this.tab === 'stats') await this.loadStats()
      if (this.tab === 'categories') await this.loadCategories()
      if (this.tab === 'products') await this.loadProducts()
    },
    async loadStats () {
      try {
        this.stats = await adminStats()
        this.renderCharts()
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    renderCharts () {
      const monthly = echarts.init(this.$refs.monthly)
      monthly.setOption({
        title: { text: '月度成交订单' },
        tooltip: { trigger: 'axis' },
        grid: { left: 40, right: 20, bottom: 35 },
        xAxis: { type: 'category', data: this.stats.monthly.map(i => i.name) },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data: this.stats.monthly.map(i => i.count), itemStyle: { color: '#0066cc' } }]
      })
      const hot = echarts.init(this.$refs.hot)
      hot.setOption({
        title: { text: '热销商品 Top 10' },
        tooltip: { trigger: 'axis' },
        grid: { left: 40, right: 20, bottom: 55 },
        xAxis: { type: 'category', data: this.stats.hotProducts.map(i => i.name), axisLabel: { rotate: 25 } },
        yAxis: { type: 'value' },
        series: [{ type: 'line', smooth: true, data: this.stats.hotProducts.map(i => i.count), itemStyle: { color: '#0066cc' } }]
      })
    },
    async loadCategories () {
      this.categories = await adminCategories()
    },
    async addCategory () {
      if (!this.category.name) {
        this.notice('请填写分类名称', 'error')
        return
      }
      await adminAddCategory(this.category)
      this.category = { name: '', sort: 0, enabled: true }
      this.notice('新增成功')
      await this.loadCategories()
    },
    async saveCategory (category) {
      await adminUpdateCategory(category.id, category)
      this.notice('保存成功')
      await this.loadCategories()
    },
    async delCategory (id) {
      if (!window.confirm('确认删除该分类吗？')) return
      await adminDeleteCategory(id)
      this.notice('删除成功')
      await this.loadCategories()
    },
    async searchProducts () {
      this.query.page = 1
      await this.loadProducts()
    },
    async loadProducts () {
      const params = { ...this.query, status: this.query.status || undefined }
      const data = await listProducts(params)
      this.products = data.rows || []
      this.total = data.total || 0
    },
    async turn (step) {
      this.query.page += step
      await this.loadProducts()
    },
    async productStatus (id, status) {
      await adminProductStatus(id, status)
      this.notice('操作成功')
      await this.loadProducts()
    },
    image (url) {
      return url ? `http://localhost:8080${url}` : 'https://dummyimage.com/700x700/f5f5f7/1d1d1f&text=Item'
    },
    statusText (status) {
      return { ON_SALE: '在售', OFF_SALE: '已下架', SOLD: '已售出' }[status] || status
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
.admin-tabs {
  justify-content: center;
}

.summary-grid,
.chart-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
}

.chart-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
  margin-top: 20px;
}

.summary strong {
  display: block;
  margin: 8px 0;
  font-size: 40px;
  font-weight: 600;
}

.summary span {
  color: #7a7a7a;
}

.chart {
  height: 360px;
}

.category-panel {
  margin-bottom: 24px;
}

@media (max-width: 833px) {
  .summary-grid,
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
