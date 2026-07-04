<template>
  <div id="app">
    <header v-if="$route.path !== '/login'" class="topbar">
      <div class="nav-inner">
        <router-link class="brand" to="/">
          <span class="brand-mark">校</span>
          <span>校园二手</span>
        </router-link>
        <button class="menu-btn" @click="menuOpen = !menuOpen" aria-label="切换菜单">☰</button>
        <nav class="nav-links" :class="{ open: menuOpen }" @click="menuOpen=false">
          <router-link to="/">商品市场</router-link>
          <router-link to="/publish">发布商品</router-link>
          <router-link to="/mine">我的交易</router-link>
          <router-link v-if="user && user.role === 'ROLE_ADMIN'" to="/admin">后台管理</router-link>
          <button @click.stop="logout">退出</button>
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
      menuOpen: false
    }
  },
  computed: {
    user () {
      const raw = localStorage.getItem('user')
      return raw ? JSON.parse(raw) : null
    }
  },
  watch: {
    '$route.path' () {
      this.menuOpen = false
    }
  },
  methods: {
    logout () {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      this.menuOpen = false
      this.$router.push('/login')
    }
  }
}
</script>
