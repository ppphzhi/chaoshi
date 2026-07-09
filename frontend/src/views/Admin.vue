<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">管理后台</h1>
        <div class="subbar-actions">
          <button class="link hide-mobile" @click="load">刷新</button>
          <button class="btn" @click="tab='stats'">回到总览</button>
        </div>
      </div>
    </div>

    <section class="tile dark">
      <div class="tile-inner hero center">
        <div>
          <p class="eyebrow">后台管理</p>
          <h2 class="hero-title">这里处理审核、举报和公告</h2>
          <p class="lead">在这里处理商品审核、用户认证、举报、首页推荐和公告内容。</p>
          <div class="tabs admin-tabs">
            <button v-for="item in tabs" :key="item.key" class="btn" :class="{ secondary: tab !== item.key }" @click="tab=item.key">{{ item.label }}</button>
          </div>
        </div>
      </div>
    </section>

    <section v-if="tab==='stats'" class="tile parchment">
      <div class="tile-inner">
        <div class="summary-grid">
          <div class="utility-card summary"><p class="eyebrow">交易</p><strong>{{ statSummary.orderCount }}</strong><span>近期订单总数</span></div>
          <div class="utility-card summary"><p class="eyebrow">金额</p><strong>¥{{ statSummary.amount }}</strong><span>近期交易金额</span></div>
          <div class="utility-card summary"><p class="eyebrow">热销</p><strong>{{ statSummary.hotCount }}</strong><span>热门商品数量</span></div>
        </div>
        <div class="chart-grid">
          <div class="utility-card"><div ref="monthly" class="chart"></div></div>
          <div class="utility-card"><div ref="hot" class="chart"></div></div>
        </div>
      </div>
    </section>

    <section v-if="tab==='products'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">商品审核</h2>
        <div class="search-panel">
          <input v-model.trim="query.keyword" placeholder="搜索商品名称或编号">
          <select v-model="query.status"><option value="">全部状态</option><option value="PENDING">待审核</option><option value="ON_SALE">在售</option><option value="OFF_SALE">已下架</option><option value="RESERVED">预留中</option><option value="SOLD">已售出</option><option value="REJECTED">已驳回</option></select>
          <select v-model.number="query.size"><option :value="12">每页 12 条</option><option :value="24">每页 24 条</option></select>
          <button class="btn" @click="searchProducts">查询</button>
        </div>
        <div v-if="!products.length" class="empty">暂无待处理商品</div>
        <div v-else class="utility-grid">
          <article v-for="item in products" :key="item.id" class="product-card">
            <img class="cover product-shadow" :src="image(item.imageUrl)" alt="" @error="fallbackImage">
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-meta">{{ item.sellerName }} · {{ item.categoryName }} · {{ item.quality || '-' }}</p>
            <p class="card-meta">状态：{{ statusText(item.status) }} · 审核：{{ auditText(item.auditStatus) }}</p>
            <p class="card-desc">{{ item.description || '暂无商品描述' }}</p>
            <div class="card-bottom"><span class="price">¥{{ item.price }}</span></div>
            <div class="cta-row compact">
              <button class="btn pearl" @click="audit(item.id, true)">通过审核</button>
              <button class="btn pearl" @click="audit(item.id, false)">驳回</button>
              <button class="btn pearl" :disabled="item.status==='SOLD'" @click="productStatus(item.id, 'OFF_SALE')">下架</button>
            </div>
          </article>
        </div>
        <PaginationBar
          :page="query.page"
          :size="query.size"
          :total="total"
          :current-count="products.length"
          :show-jump="false"
          @request-page="changeProductsPage"
          @change-size="changeProductsSize"
        />
      </div>
    </section>

    <section v-if="tab==='showcase'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">首页推荐</h2>
        <div class="showcase-picker">
          <article v-for="slot in [1, 2, 3, 4]" :key="slot" class="utility-card">
            <p class="eyebrow">推荐位 {{ slot }}</p>
            <h3 class="card-title">{{ showcaseTitle(slot) }}</h3>
            <select v-model.number="showcaseSelection[slot]">
              <option value="">请选择商品</option>
              <option v-for="item in showcaseProducts" :key="item.id" :value="item.id">{{ item.title }}</option>
            </select>
            <div class="cta-row compact">
              <button class="btn pearl" @click="setHomeShowcase(slot)">设置推荐</button>
              <button class="link" @click="clearHomeShowcase(slot)">清除推荐</button>
            </div>
          </article>
        </div>
        <p v-if="homeShowcaseAlerts" class="card-meta">{{ homeShowcaseAlerts }}</p>
      </div>
    </section>

    <section v-if="tab==='users'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">用户管理</h2>
        <div class="search-panel">
          <input v-model.trim="userQuery.keyword" placeholder="搜索用户名、昵称或学号">
          <select v-model="userQuery.verifyStatus"><option value="">全部认证状态</option><option value="PENDING">待审核</option><option value="APPROVED">已通过</option><option value="REJECTED">已拒绝</option></select>
          <button class="btn" @click="loadUsers">查询</button>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>账号</th><th>昵称</th><th>真实姓名</th><th>校园号</th><th>手机号</th><th>认证状态</th><th>状态</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="u in users" :key="u.id">
                <td>{{ u.username }}</td><td>{{ u.nickname }}</td><td>{{ u.realName || '-' }}</td><td>{{ u.campusNo || '-' }}</td><td>{{ u.phone || '-' }}</td>
                <td><span class="badge">{{ verifyText(u.verifyStatus) }}</span></td><td>{{ u.enabled ? '启用' : '停用' }}</td>
                <td>
                  <div class="table-actions">
                    <button class="link" @click="verifyUser(u.id, 'APPROVED')">通过</button>
                    <button class="link" @click="verifyUser(u.id, 'REJECTED')">拒绝</button>
                    <button class="link" @click="enableUser(u.id, !u.enabled)">{{ u.enabled ? '停用' : '启用' }}</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <section v-if="tab==='reports'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">举报处理</h2>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>举报人</th><th>目标</th><th>类型</th><th>详情</th><th>状态</th><th>处理结果</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="r in reports" :key="r.id">
                <td>{{ r.reporterName }}</td><td>{{ r.targetType }} #{{ r.targetId }}</td><td>{{ r.type }}</td><td>{{ r.content }}</td><td>{{ reportStatusText(r.status) }}</td>
                <td>
                  <select v-model="r.reportResult">
                    <option value="OFF_SALE">已核实，举报商品下架处理</option>
                    <option value="IGNORE">举报不成立，不予处理</option>
                  </select>
                </td>
                <td><button class="link" @click="handleReport(r)">提交结果</button></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <section v-if="tab==='categories'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">分类管理</h2>
        <div class="search-panel category-panel">
          <input v-model.trim="category.name" placeholder="分类名称">
          <input v-model.number="category.sort" type="number" placeholder="排序">
          <select v-model="category.enabled"><option :value="true">启用</option><option :value="false">停用</option></select>
          <button class="btn" @click="addCategory">新增分类</button>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>名称</th><th>排序</th><th>状态</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="c in categories" :key="c.id">
                <td><input v-model.trim="c.name"></td><td><input v-model.number="c.sort" type="number"></td>
                <td><select v-model="c.enabled"><option :value="true">启用</option><option :value="false">停用</option></select></td>
                <td>
                  <div class="table-actions">
                    <button class="link" @click="saveCategory(c)">保存</button>
                    <button class="link motion-delete" @click="delCategory(c.id)">删除</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <section v-if="tab==='announcements'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">公告管理</h2>
        <form class="form announce-form" @submit.prevent="addAnnouncement">
          <input v-model.trim="announcement.title" placeholder="公告标题" required>
          <textarea v-model.trim="announcement.content" placeholder="公告内容" required></textarea>
          <div class="cta-row"><button class="btn" type="submit">发布公告</button></div>
        </form>
        <div class="utility-grid">
          <article v-for="a in announcements" :key="a.id" class="utility-card">
            <h3 class="card-title">{{ a.title }}</h3><p class="card-desc">{{ a.content }}</p>
            <button class="link motion-delete" @click="deleteAnnouncement(a.id)">删除</button>
          </article>
        </div>
      </div>
    </section>

    <div v-if="toast.text" class="toast" :class="{ error: toast.type === 'error' }">{{ toast.text }}</div>
  </section>
</template>

<script>
import PaginationBar from '../components/PaginationBar.vue'
import * as echarts from 'echarts'
import { adminAddAnnouncement, adminAddCategory, adminAnnouncements, adminAuditProduct, adminCategories, adminClearHomeShowcase, adminDeleteAnnouncement, adminDeleteCategory, adminEnableUser, adminHandleReport, adminHomeShowcase, adminReports, adminSetHomeShowcase, adminStats, adminUpdateCategory, adminUsers, adminVerifyUser, adminProductStatus, listProducts, signImage } from '../api'
import { API_ORIGIN } from '../api/request'
import { applyImageFallback, normalizeImageKey, PRODUCT_IMAGE_FALLBACK, PREVIEW_IMAGE_FALLBACK, resolveImageUrl } from '../utils/display'

export default {
  components: { PaginationBar },
  data () {
    return {
      tab: 'stats',
      tabs: [
        { key: 'stats', label: '数据概览' }, { key: 'products', label: '商品审核' }, { key: 'users', label: '用户管理' },
        { key: 'reports', label: '举报处理' }, { key: 'showcase', label: '首页推荐' }, { key: 'categories', label: '分类管理' }, { key: 'announcements', label: '公告管理' }
      ],
      products: [], users: [], reports: [], categories: [], announcements: [], total: 0,
      homeShowcase: [],
      homeShowcaseAlerts: '',
      showcaseProducts: [],
      showcaseSelection: {},
      stats: { monthly: [], hotProducts: [] },
      query: { keyword: '', status: '', page: 1, size: 12 },
      userQuery: { keyword: '', verifyStatus: '' },
      category: { name: '', sort: 0, enabled: true },
      announcement: { title: '', content: '', pinned: false, enabled: true },
      signedImages: {},
      toast: { text: '', type: 'success' }
    }
  },
  computed: {
    statSummary () {
      const orderCount = this.stats.monthly.reduce((sum, item) => sum + Number(item.count || 0), 0)
      const amount = this.stats.monthly.reduce((sum, item) => sum + Number(item.amount || 0), 0).toFixed(2)
      return { orderCount, amount, hotCount: this.stats.hotProducts.length }
    }
  },
  watch: { tab () { this.$nextTick(this.load) } },
  mounted () { this.load() },
  methods: {
    async load () {
      if (this.tab === 'stats') await this.loadStats()
      if (this.tab === 'products') await this.loadProducts()
      if (this.tab === 'users') await this.loadUsers()
      if (this.tab === 'reports') await this.loadReports()
      if (this.tab === 'showcase') await this.loadShowcase()
      if (this.tab === 'categories') this.categories = await adminCategories()
      if (this.tab === 'announcements') this.announcements = await adminAnnouncements()
    },
    async loadReports () {
      const reports = await adminReports()
      this.reports = (reports || []).map(item => ({
        ...item,
        reportResult: item.result && item.result.includes('举报不成立') ? 'IGNORE' : 'OFF_SALE'
      }))
    },
    async loadStats () {
      this.stats = await adminStats()
      this.$nextTick(this.renderCharts)
    },
    renderCharts () {
      if (!this.$refs.monthly || !this.$refs.hot) return
      echarts.init(this.$refs.monthly).setOption({ title: { text: '月度交易概览' }, tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: this.stats.monthly.map(i => i.name) }, yAxis: { type: 'value' }, series: [{ type: 'bar', data: this.stats.monthly.map(i => i.count), itemStyle: { color: '#0066cc' } }] })
      echarts.init(this.$refs.hot).setOption({ title: { text: '热销商品 Top 10' }, tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: this.stats.hotProducts.map(i => i.name), axisLabel: { rotate: 25 } }, yAxis: { type: 'value' }, series: [{ type: 'line', smooth: true, data: this.stats.hotProducts.map(i => i.count), itemStyle: { color: '#0066cc' } }] })
    },
    async loadProducts () {
      const data = await listProducts({ ...this.query, status: this.query.status || undefined })
      this.total = data.total || 0
      const totalPages = Math.max(1, Math.ceil(this.total / Math.max(1, this.query.size)))
      if (this.query.page > totalPages) {
        this.query.page = totalPages
        return this.loadProducts()
      }
      this.products = data.rows || []
      this.products.forEach(i => this.ensureImage(i.imageUrl))
    },
    async searchProducts () { this.query.page = 1; await this.loadProducts() },
    async changeProductsPage (page) {
      this.query.page = page
      await this.loadProducts()
    },
    async changeProductsSize (size) {
      this.query.size = size
      this.query.page = 1
      await this.loadProducts()
    },
    async loadShowcase () {
      const [showcase, productData] = await Promise.all([
        adminHomeShowcase(),
        listProducts({ status: 'ON_SALE', auditStatus: 'APPROVED', page: 1, size: 30 })
      ])
      this.homeShowcase = showcase || []
      this.showcaseProducts = productData.rows || []
      const selection = {}
      this.homeShowcase.forEach(item => { selection[item.slotNo] = item.productId })
      this.showcaseSelection = selection
    },
    showcaseTitle (slotNo) {
      const item = this.homeShowcase.find(row => row.slotNo === slotNo)
      return item ? item.title : '未设置'
    },
    async setHomeShowcase (slotNo) {
      const productId = this.showcaseSelection[slotNo]
      if (!productId) {
        this.homeShowcaseAlerts = '请先选择一个商品'
        return
      }
      await adminSetHomeShowcase(slotNo, productId)
      this.homeShowcaseAlerts = '推荐位已设置'
      await this.loadShowcase()
    },
    async clearHomeShowcase (slotNo) {
      await adminClearHomeShowcase(slotNo)
      this.homeShowcaseAlerts = '推荐位已清除'
      await this.loadShowcase()
    },
    async audit (id, pass) {
      const reason = pass ? '' : (window.prompt('请输入驳回原因', '商品信息不符合上架规范') || '商品信息不符合上架规范')
      await adminAuditProduct(id, pass, reason)
      this.notice('审核已提交')
      await this.loadProducts()
    },
    async productStatus (id, status) { await adminProductStatus(id, status); this.notice('商品状态已更新'); await this.loadProducts() },
    async loadUsers () { this.users = await adminUsers({ ...this.userQuery, verifyStatus: this.userQuery.verifyStatus || undefined }) },
    async verifyUser (id, verifyStatus) { await adminVerifyUser(id, verifyStatus); this.notice('用户认证状态已更新'); await this.loadUsers() },
    async enableUser (id, enabled) { await adminEnableUser(id, enabled); this.notice('用户启用状态已更新'); await this.loadUsers() },
    async handleReport (report) {
      const result = report.reportResult === 'IGNORE'
        ? '举报不成立，不予处理'
        : '已核实，举报商品下架处理'
      await adminHandleReport(report.id, 'DONE', result)
      this.notice('举报结果已提交')
      await this.loadReports()
    },
    async addCategory () { await adminAddCategory(this.category); this.category = { name: '', sort: 0, enabled: true }; this.categories = await adminCategories() },
    async saveCategory (category) { await adminUpdateCategory(category.id, category); this.notice('分类已保存'); this.categories = await adminCategories() },
    async delCategory (id) { if (!window.confirm('确定要删除这个分类吗？')) return; await adminDeleteCategory(id); this.categories = await adminCategories() },
    async addAnnouncement () { await adminAddAnnouncement(this.announcement); this.announcement = { title: '', content: '', pinned: false, enabled: true }; this.announcements = await adminAnnouncements() },
    async deleteAnnouncement (id) {
      if (!window.confirm('确定要删除这条公告吗？')) return
      try {
        await adminDeleteAnnouncement(id)
        this.notice('公告已删除')
        this.announcements = await adminAnnouncements()
      } catch (e) {
        this.notice(e.message, 'error')
      }
    },
    image (url) { return resolveImageUrl(url, PRODUCT_IMAGE_FALLBACK) },
    fallbackImage (event) { applyImageFallback(event) },
    async ensureImage (objectName) { const key = normalizeImageKey(objectName); if (!key || this.signedImages[key]) return; const url = await signImage(key); this.$set(this.signedImages, key, url.startsWith('/') ? API_ORIGIN + url : url) },
    statusText (s) { return { PENDING: '待审核', ON_SALE: '在售', OFF_SALE: '已下架', RESERVED: '预留中', SOLD: '已售出', REJECTED: '已驳回' }[s] || s },
    auditText (s) { return { APPROVED: '已通过', PENDING: '待审核', REJECTED: '已驳回' }[s] || s },
    reportStatusText (s) { return { PENDING: '待处理', DONE: '已处理' }[s] || s },
    verifyText (s) { return { APPROVED: '已通过', PENDING: '待审核', REJECTED: '已拒绝' }[s] || s },
    notice (text, type = 'success') { this.toast = { text, type }; clearTimeout(this.timer); this.timer = setTimeout(() => { this.toast.text = '' }, 2200) }
  }
}
</script>

<style scoped>
.admin-tabs { justify-content: center; }
.summary-grid, .chart-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 20px; }
.chart-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); margin-top: 20px; }
.summary strong { display: block; margin: 8px 0; font-size: 40px; font-weight: 600; }
.summary span { color: #7a7a7a; }
.chart { height: 360px; }
.category-panel, .announce-form { margin-bottom: 24px; }
.showcase-picker { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; }
.compact { margin-top: 0; }
@media (max-width: 833px) { .summary-grid, .chart-grid { grid-template-columns: 1fr; } }
</style>
