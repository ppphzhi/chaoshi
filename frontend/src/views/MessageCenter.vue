<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">消息中心</h1>
        <div class="subbar-actions">
          <router-link class="btn" to="/mine">返回个人中心</router-link>
        </div>
      </div>
    </div>

    <section class="tile parchment">
      <div class="tile-inner">
        <p class="eyebrow">公告</p>
        <h2 class="page-title">消息和公告</h2>
        <div v-if="loading" class="empty">消息加载中...</div>
        <div v-else class="utility-grid">
          <article v-for="item in announcements" :key="item.id" class="utility-card">
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-desc">{{ item.content }}</p>
            <p class="card-meta">{{ item.pinned ? '置顶公告' : '普通公告' }}</p>
          </article>
          <article class="utility-card">
            <h3 class="card-title">交易提醒</h3>
            <p class="card-desc">这里会显示审核结果、订单变化和消息提醒。</p>
          </article>
          <article class="utility-card">
            <h3 class="card-title">安全提示</h3>
            <p class="card-desc">请在确认收货并完成验货后，再执行订单确认操作。</p>
          </article>
        </div>
      </div>
    </section>
  </section>
</template>

<script>
import { listAnnouncements } from '../api'

export default {
  data () {
    return {
      loading: false,
      announcements: []
    }
  },
  created () {
    this.load()
  },
  methods: {
    async load () {
      this.loading = true
      try {
        this.announcements = await listAnnouncements()
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
