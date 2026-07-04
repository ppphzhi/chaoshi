<template>
  <section class="login-page">
    <div class="login-hero">
      <p class="eyebrow">Campus Market</p>
      <h1 class="hero-title">让校园闲置，重新被看见。</h1>
      <p class="lead">发布、收藏、下单和管理，保持轻量而清晰。</p>
      <div class="login-device">
        <div class="device-screen">
          <span>二手教材</span>
          <strong>￥18.00</strong>
        </div>
      </div>
    </div>

    <div class="login-panel">
      <div class="login-tabs">
        <button class="btn" :class="{ secondary: mode !== 'login' }" @click="mode='login'">登录</button>
        <button class="btn" :class="{ secondary: mode !== 'register' }" @click="mode='register'">注册</button>
      </div>
      <form class="form" @submit.prevent="submit">
        <input v-model.trim="form.username" placeholder="用户名" required>
        <input v-model="form.password" placeholder="密码" type="password" required>
        <input v-if="mode==='register'" v-model.trim="form.nickname" placeholder="昵称" required>
        <input v-if="mode==='register'" v-model.trim="form.phone" placeholder="手机号">
        <button class="btn" type="submit" :disabled="loading">{{ loading ? '处理中...' : submitText }}</button>
      </form>
      <p class="hint">测试账号：admin / 123456，alice / 123456</p>
      <p v-if="error" class="error">{{ error }}</p>
    </div>
  </section>
</template>

<script>
import { login, register } from '../api'

export default {
  data () {
    return {
      mode: 'login',
      loading: false,
      error: '',
      form: {
        username: 'admin',
        password: '123456',
        nickname: '',
        phone: ''
      }
    }
  },
  computed: {
    submitText () {
      return this.mode === 'login' ? '登录' : '注册并登录'
    }
  },
  methods: {
    async submit () {
      this.error = ''
      this.loading = true
      try {
        if (this.mode === 'register') {
          await register(this.form)
        }
        const data = await login({ username: this.form.username, password: this.form.password })
        localStorage.setItem('token', data.token)
        localStorage.setItem('user', JSON.stringify(data.user))
        this.$router.push('/')
      } catch (e) {
        this.error = e.message
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(340px, 420px);
  align-items: center;
  gap: 48px;
  padding: 64px min(6vw, 80px);
  background: #f5f5f7;
}

.login-hero {
  min-height: 640px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-device {
  width: min(520px, 100%);
  aspect-ratio: 16 / 10;
  display: grid;
  place-items: center;
  margin-top: 52px;
  border-radius: 18px;
  background: #ffffff;
}

.device-screen {
  width: 76%;
  aspect-ratio: 16 / 9;
  display: grid;
  place-items: center;
  border-radius: 18px;
  color: #ffffff;
  background: #272729;
  box-shadow: rgba(0, 0, 0, .22) 3px 5px 30px 0;
}

.device-screen span,
.device-screen strong {
  display: block;
}

.device-screen strong {
  font-size: 40px;
}

.login-panel {
  border: 1px solid #e0e0e0;
  border-radius: 18px;
  padding: 28px;
  background: #ffffff;
}

.login-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.login-tabs .btn {
  flex: 1;
}

.hint {
  margin: 18px 0 0;
  color: #7a7a7a;
  font-size: 12px;
}

.error {
  margin: 12px 0 0;
  color: #1d1d1f;
  font-size: 14px;
}

@media (max-width: 833px) {
  .login-page {
    grid-template-columns: 1fr;
    padding: 40px 18px;
  }

  .login-hero {
    min-height: auto;
    text-align: center;
  }

  .login-device {
    margin: 36px auto 0;
  }
}
</style>
