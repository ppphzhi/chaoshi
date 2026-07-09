<template>
  <section class="login-page">
    <div class="login-hero">
      <p class="eyebrow">校园闲置交易</p>
      <h1 class="hero-title">在这里发布和寻找闲置商品</h1>
      <p class="lead">注册后就能发布商品、收藏商品和管理订单，操作都在这里完成。</p>
      <div class="login-device">
        <div class="device-screen">
          <span>校园教材</span>
          <strong>¥18.00</strong>
        </div>
      </div>
    </div>

    <div class="login-panel">
      <div class="login-tabs">
        <button class="btn" :class="{ secondary: mode !== 'login' }" @click="mode = 'login'">登录</button>
        <button class="btn" :class="{ secondary: mode !== 'register' }" @click="mode = 'register'">注册</button>
      </div>
      <form class="form" @submit.prevent="submit">
        <input v-model.trim="form.username" placeholder="用户名" required>
        <div class="password-field">
          <input v-model="form.password" placeholder="密码" :type="showPassword ? 'text' : 'password'" required>
          <button class="toggle-btn" type="button" @click="showPassword = !showPassword">{{ showPassword ? '隐藏' : '显示' }}</button>
        </div>
        <div v-if="mode === 'register'" class="password-field">
          <input v-model="form.confirmPassword" placeholder="确认密码" :type="showConfirmPassword ? 'text' : 'password'" required>
          <button class="toggle-btn" type="button" @click="showConfirmPassword = !showConfirmPassword">{{ showConfirmPassword ? '隐藏' : '显示' }}</button>
        </div>
        <input v-if="mode === 'register'" v-model.trim="form.nickname" placeholder="昵称" required>
        <input v-if="mode === 'register'" v-model.trim="form.phone" placeholder="手机号" type="tel" pattern="[0-9]{11}" required>
        <button class="btn" type="submit" :disabled="loading">{{ loading ? '处理中...' : submitText }}</button>
      </form>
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
      showPassword: false,
      showConfirmPassword: false,
      form: {
        username: '',
        password: '',
        confirmPassword: '',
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
      if (this.mode === 'register' && this.form.password !== this.form.confirmPassword) {
        this.error = '两次输入的密码不一致'
        return
      }
      this.loading = true
      try {
        if (this.mode === 'register') {
          const { confirmPassword, ...registerForm } = this.form
          await register(registerForm)
        }
        const data = await login({ username: this.form.username, password: this.form.password })
        localStorage.setItem('token', data.token)
        localStorage.setItem('user', JSON.stringify(data.user))
        this.$router.push('/market')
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

.password-field {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  align-items: center;
  gap: 8px;
}

.password-field input {
  min-width: 0;
}

.toggle-btn {
  min-height: 44px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 0 12px;
  background: #ffffff;
  color: #0066cc;
  cursor: pointer;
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
