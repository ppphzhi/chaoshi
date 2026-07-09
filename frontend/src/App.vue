<template>
  <div id="app">
    <header v-if="$route.path !== '/login'" class="topbar">
      <div class="nav-inner">
        <router-link class="brand" to="/">
          <span class="brand-mark">校</span>
          <span>校园二手</span>
        </router-link>
        <button class="menu-btn" @click="menuOpen = !menuOpen" aria-label="切换菜单">☰</button>
        <nav class="nav-links" :class="{ open: menuOpen }" @click="menuOpen = false">
          <router-link to="/">首页</router-link>
          <router-link v-if="!user" to="/login">登录</router-link>
          <router-link to="/market">商品市场</router-link>
          <router-link v-if="user" to="/publish">发布商品</router-link>
          <router-link v-if="user" to="/messages">消息中心</router-link>
          <router-link v-if="user" to="/mine">我的交易</router-link>
          <router-link v-if="user" to="/reviews">评价中心</router-link>
          <router-link v-if="isAdmin" to="/admin">后台管理</router-link>
          <button v-if="user" @click.stop="logout">退出</button>
        </nav>
      </div>
    </header>
    <main>
      <router-view />
    </main>
  </div>
</template>

<script>
export default {
  data () {
    return {
      menuOpen: false,
      currentUser: null
    }
  },
  computed: {
    user () {
      return this.currentUser
    },
    isAdmin () {
      return this.user && (this.user.role === 'ROLE_ADMIN' || this.user.role === 'ROLE_SUPER_ADMIN')
    }
  },
  created () {
    this.loadUser()
  },
  watch: {
    '$route.path' () {
      this.menuOpen = false
      this.loadUser()
    }
  },
  methods: {
    loadUser () {
      const raw = localStorage.getItem('user')
      if (!raw) {
        this.currentUser = null
        return
      }
      try {
        this.currentUser = JSON.parse(raw)
      } catch (error) {
        localStorage.removeItem('user')
        localStorage.removeItem('token')
        this.currentUser = null
      }
    },
    logout () {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      this.menuOpen = false
      this.currentUser = null
      if (this.$route.path !== '/') {
        this.$router.push('/')
      }
    }
  }
}
</script>
