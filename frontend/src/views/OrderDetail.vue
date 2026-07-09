<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">订单详情</h1>
        <div class="subbar-actions">
          <router-link class="btn" to="/mine">返回个人中心</router-link>
        </div>
      </div>
    </div>

    <section class="tile parchment">
      <div class="tile-inner">
        <div v-if="loading" class="empty">订单信息加载中...</div>
        <div v-else-if="!order" class="empty">未找到该订单</div>
        <div v-else class="utility-card">
          <h2 class="section-title">{{ order.productTitle || '订单商品信息' }}</h2>
          <p class="card-meta">订单号：{{ order.orderNo }}</p>
          <p class="card-meta">买家：{{ order.buyerName || '-' }} · 卖家：{{ order.sellerName || '-' }}</p>
          <p class="card-meta">成交价：{{ formatMoney(order.price) }} · 当前状态：<span class="badge">{{ orderText(order.status) }}</span></p>
          <p class="card-meta" v-if="order.cancelReason">取消原因：{{ order.cancelReason }}</p>
          <p class="card-desc">创建时间：{{ order.createTime || '-' }}</p>
        </div>
      </div>
    </section>
  </section>
</template>

<script>
import { orderDetail } from '../api'
import { formatMoney } from '../utils/display'

export default {
  data () {
    return {
      loading: false,
      order: null
    }
  },
  created () {
    this.load()
  },
  methods: {
    formatMoney,
    async load () {
      this.loading = true
      try {
        this.order = await orderDetail(this.$route.params.id)
      } finally {
        this.loading = false
      }
    },
    orderText (value) {
      return {
        PENDING_CONFIRM: '待确认',
        DONE: '已完成',
        CANCELLED: '已取消'
      }[value] || value
    }
  }
}
</script>
