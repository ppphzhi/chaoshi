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
          <h2 class="hero-title">审核、监管、统计。</h2>
          <p class="lead">覆盖实名审核、商品审核、举报处理、公告发布和交易数据统计。</p>
          <div class="tabs admin-tabs">
            <button v-for="item in tabs" :key="item.key" class="btn" :class="{ secondary: tab !== item.key }" @click="tab=item.key">{{ item.label }}</button>
          </div>
        </div>
      </div>
    </section>

    <section v-if="tab==='stats'" class="tile parchment">
      <div class="tile-inner">
        <div class="summary-grid">
          <div class="utility-card summary"><p class="eyebrow">Orders</p><strong>{{ statSummary.orderCount }}</strong><span>成交订单</span></div>
          <div class="utility-card summary"><p class="eyebrow">Amount</p><strong>￥{{ statSummary.amount }}</strong><span>成交金额</span></div>
          <div class="utility-card summary"><p class="eyebrow">Hot</p><strong>{{ statSummary.hotCount }}</strong><span>热销商品</span></div>
        </div>
        <div class="chart-grid">
          <div class="utility-card"><div ref="monthly" class="chart"></div></div>
          <div class="utility-card"><div ref="hot" class="chart"></div></div>
        </div>
      </div>
    </section>

    <section v-if="tab==='products'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">商品审核与管理</h2>
        <div class="search-panel">
          <input v-model.trim="query.keyword" placeholder="搜索商品">
          <select v-model="query.status"><option value="">全部状态</option><option value="PENDING">待审核</option><option value="ON_SALE">在售</option><option value="OFF_SALE">已下架</option><option value="RESERVED">已预定</option><option value="SOLD">已售出</option><option value="REJECTED">已驳回</option></select>
          <select v-model.number="query.size"><option :value="12">每页 12 个</option><option :value="24">每页 24 个</option></select>
          <button class="btn" @click="searchProducts">查询</button>
        </div>
        <div v-if="!products.length" class="empty">暂无商品数据</div>
        <div v-else class="utility-grid">
          <article v-for="item in products" :key="item.id" class="product-card">
            <img class="cover product-shadow" :src="image(item.imageUrl)" alt="">
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-meta">{{ item.sellerName }} · {{ item.categoryName }} · {{ item.quality || '-' }}</p>
            <p class="card-meta">状态：{{ statusText(item.status) }} · 审核：{{ auditText(item.auditStatus) }}</p>
            <p class="card-desc">{{ item.description || '暂无描述' }}</p>
            <div class="card-bottom"><span class="price">￥{{ item.price }}</span></div>
            <div class="cta-row compact">
              <button class="btn pearl" @click="audit(item.id, true)">通过</button>
              <button class="btn pearl" @click="audit(item.id, false)">驳回</button>
              <button class="btn pearl" :disabled="item.status==='SOLD'" @click="productStatus(item.id, 'OFF_SALE')">下架</button>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section v-if="tab==='users'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">用户实名与账号管理</h2>
        <div class="search-panel">
          <input v-model.trim="userQuery.keyword" placeholder="用户名、昵称、姓名、学号">
          <select v-model="userQuery.verifyStatus"><option value="">全部实名状态</option><option value="PENDING">待审核</option><option value="APPROVED">已通过</option><option value="REJECTED">已驳回</option></select>
          <button class="btn" @click="loadUsers">查询</button>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>账号</th><th>昵称</th><th>姓名</th><th>学号/工号</th><th>手机</th><th>实名</th><th>状态</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="u in users" :key="u.id">
                <td>{{ u.username }}</td><td>{{ u.nickname }}</td><td>{{ u.realName || '-' }}</td><td>{{ u.campusNo || '-' }}</td><td>{{ u.phone || '-' }}</td>
                <td><span class="badge">{{ verifyText(u.verifyStatus) }}</span></td><td>{{ u.enabled ? '正常' : '封禁' }}</td>
                <td>
                  <button class="link" @click="verifyUser(u.id, 'APPROVED')">通过</button>
                  <button class="link" @click="verifyUser(u.id, 'REJECTED')">驳回</button>
                  <button class="link" @click="enableUser(u.id, !u.enabled)">{{ u.enabled ? '封禁' : '解封' }}</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <section v-if="tab==='reports'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">举报与反馈</h2>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>举报人</th><th>对象</th><th>类型</th><th>内容</th><th>状态</th><th>处理</th></tr></thead>
            <tbody>
              <tr v-for="r in reports" :key="r.id">
                <td>{{ r.reporterName }}</td><td>{{ r.targetType }} #{{ r.targetId }}</td><td>{{ r.type }}</td><td>{{ r.content }}</td><td>{{ r.status }}</td>
                <td><button class="link" @click="handleReport(r.id)">处理完成</button></td>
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
          <button class="btn" @click="addCategory">新增</button>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>名称</th><th>排序</th><th>状态</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="c in categories" :key="c.id">
                <td><input v-model.trim="c.name"></td><td><input v-model.number="c.sort" type="number"></td>
                <td><select v-model="c.enabled"><option :value="true">启用</option><option :value="false">停用</option></select></td>
                <td><button class="link" @click="saveCategory(c)">保存</button><button class="link motion-delete" @click="delCategory(c.id)">删除</button></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <section v-if="tab==='announcements'" class="tile parchment">
      <div class="tile-inner">
        <h2 class="section-title">系统公告</h2>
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
import * as echarts from 'echarts'
import { adminAddAnnouncement, adminAddCategory, adminAnnouncements, adminAuditProduct, adminCategories, adminDeleteAnnouncement, adminDeleteCategory, adminEnableUser, adminHandleReport, adminReports, adminStats, adminUpdateCategory, adminUsers, adminVerifyUser, adminProductStatus, listProducts, signImage } from '../api'

export default {
  data () {
    return {
      tab: 'stats',
      tabs: [
        { key: 'stats', label: '数据统计' }, { key: 'products', label: '商品审核' }, { key: 'users', label: '用户管理' },
        { key: 'reports', label: '举报处理' }, { key: 'categories', label: '分类管理' }, { key: 'announcements', label: '公告管理' }
      ],
      products: [], users: [], reports: [], categories: [], announcements: [], total: 0,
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
      if (this.tab === 'reports') this.reports = await adminReports()
      if (this.tab === 'categories') this.categories = await adminCategories()
      if (this.tab === 'announcements') this.announcements = await adminAnnouncements()
    },
    async loadStats () {
      this.stats = await adminStats()
      this.$nextTick(this.renderCharts)
    },
    renderCharts () {
      if (!this.$refs.monthly || !this.$refs.hot) return
      echarts.init(this.$refs.monthly).setOption({ title: { text: '月度成交订单' }, tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: this.stats.monthly.map(i => i.name) }, yAxis: { type: 'value' }, series: [{ type: 'bar', data: this.stats.monthly.map(i => i.count), itemStyle: { color: '#0066cc' } }] })
      echarts.init(this.$refs.hot).setOption({ title: { text: '热销商品 Top 10' }, tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: this.stats.hotProducts.map(i => i.name), axisLabel: { rotate: 25 } }, yAxis: { type: 'value' }, series: [{ type: 'line', smooth: true, data: this.stats.hotProducts.map(i => i.count), itemStyle: { color: '#0066cc' } }] })
    },
    async loadProducts () { const data = await listProducts({ ...this.query, status: this.query.status || undefined }); this.products = data.rows || []; this.products.forEach(i => this.ensureImage(i.imageUrl)); this.total = data.total || 0 },
    async searchProducts () { this.query.page = 1; await this.loadProducts() },
    async audit (id, pass) { const reason = pass ? '' : (window.prompt('请输入驳回原因', '商品信息不符合平台规则') || '商品信息不符合平台规则'); await adminAuditProduct(id, pass, reason); this.notice('审核完成'); await this.loadProducts() },
    async productStatus (id, status) { await adminProductStatus(id, status); this.notice('操作成功'); await this.loadProducts() },
    async loadUsers () { this.users = await adminUsers({ ...this.userQuery, verifyStatus: this.userQuery.verifyStatus || undefined }) },
    async verifyUser (id, verifyStatus) { await adminVerifyUser(id, verifyStatus); this.notice('实名状态已更新'); await this.loadUsers() },
    async enableUser (id, enabled) { await adminEnableUser(id, enabled); this.notice('账号状态已更新'); await this.loadUsers() },
    async handleReport (id) { const result = window.prompt('请输入处理结果', '已核实并处理') || '已处理'; await adminHandleReport(id, 'DONE', result); this.notice('处理完成'); this.reports = await adminReports() },
    async addCategory () { await adminAddCategory(this.category); this.category = { name: '', sort: 0, enabled: true }; this.categories = await adminCategories() },
    async saveCategory (category) { await adminUpdateCategory(category.id, category); this.notice('保存成功'); this.categories = await adminCategories() },
    async delCategory (id) { if (!window.confirm('确认删除该分类吗？')) return; await adminDeleteCategory(id); this.categories = await adminCategories() },
    async addAnnouncement () { await adminAddAnnouncement(this.announcement); this.announcement = { title: '', content: '', pinned: false, enabled: true }; this.announcements = await adminAnnouncements() },
    async deleteAnnouncement (id) { await adminDeleteAnnouncement(id); this.announcements = await adminAnnouncements() },
    image (url) { if (!url) return 'https://dummyimage.com/700x700/f5f5f7/1d1d1f&text=Item'; if (url.startsWith('http')) return url; if (url.startsWith('/uploads/')) return `http://localhost:8080${url}`; return this.signedImages[url] || 'https://dummyimage.com/700x700/f5f5f7/1d1d1f&text=Loading' },
    async ensureImage (objectName) { if (!objectName || objectName.startsWith('http') || objectName.startsWith('/uploads/') || this.signedImages[objectName]) return; const url = await signImage(objectName); this.$set(this.signedImages, objectName, url.startsWith('/') ? `http://localhost:8080${url}` : url) },
    statusText (s) { return { PENDING: '待审核', ON_SALE: '在售', OFF_SALE: '已下架', RESERVED: '已预定', SOLD: '已售出', REJECTED: '已驳回' }[s] || s },
    auditText (s) { return { APPROVED: '通过', PENDING: '待审核', REJECTED: '驳回' }[s] || s },
    verifyText (s) { return { APPROVED: '已通过', PENDING: '待审核', REJECTED: '已驳回' }[s] || s },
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
.compact { margin-top: 0; }
@media (max-width: 833px) { .summary-grid, .chart-grid { grid-template-columns: 1fr; } }
</style>
