<template>
  <section class="page-shell">
    <div class="subbar">
      <div class="subbar-inner">
        <h1 class="subbar-title">评价中心</h1>
        <div class="subbar-actions">
          <router-link class="btn" to="/mine">返回个人中心</router-link>
        </div>
      </div>
    </div>

    <section class="tile parchment">
      <div class="tile-inner">
        <p class="eyebrow">评价记录</p>
        <h2 class="page-title">收到与发出的评价</h2>
        <div v-if="loading" class="empty">评价加载中...</div>
        <div v-else-if="!reviews.length" class="empty">暂无评价记录</div>
        <div v-else class="utility-grid">
          <article v-for="item in reviews" :key="item.id" class="utility-card">
            <div class="card-meta">{{ item.fromUserName || '-' }} → {{ item.toUserName || '-' }}</div>
            <h3 class="card-title">评分 {{ item.rating }}/5</h3>
            <p class="card-desc">{{ item.content || '暂无评价内容' }}</p>
            <p class="card-meta" v-if="item.reply">回复：{{ item.reply }}</p>
          </article>
        </div>
      </div>
    </section>
  </section>
</template>

<script>
import { myReviews } from '../api'

export default {
  data () {
    return {
      loading: false,
      reviews: []
    }
  },
  created () {
    this.load()
  },
  methods: {
    async load () {
      this.loading = true
      try {
        this.reviews = await myReviews()
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
