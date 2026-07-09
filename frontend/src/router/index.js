import Vue from 'vue'
import VueRouter from 'vue-router'
const Home = () => import('../views/Home.vue')
import Login from '../views/Login.vue'
const Market = () => import('../views/Market.vue')
import Publish from '../views/Publish.vue'
import Mine from '../views/Mine.vue'
import Admin from '../views/Admin.vue'
const MessageCenter = () => import('../views/MessageCenter.vue')
const OrderDetail = () => import('../views/OrderDetail.vue')
const ReviewCenter = () => import('../views/ReviewCenter.vue')

Vue.use(VueRouter)

function getStoredUser () {
  const raw = localStorage.getItem('user')
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch (error) {
    return null
  }
}

function isAdminUser (user) {
  return user && (user.role === 'ROLE_ADMIN' || user.role === 'ROLE_SUPER_ADMIN')
}

const router = new VueRouter({
  routes: [
    { path: '/', component: Home },
    { path: '/login', component: Login, meta: { publicPage: true } },
    { path: '/market', component: Market, meta: { publicPage: true } },
    { path: '/publish', component: Publish },
    { path: '/mine', component: Mine },
    { path: '/messages', component: MessageCenter },
    { path: '/orders/:id', component: OrderDetail },
    { path: '/reviews', component: ReviewCenter },
    { path: '/admin', component: Admin, meta: { adminOnly: true } }
  ]
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const currentUser = getStoredUser()
  if (to.path === '/login' && token) {
    next('/market')
    return
  }
  if (to.meta.adminOnly) {
    if (!token) {
      next('/')
      return
    }
    if (!isAdminUser(currentUser)) {
      next('/market')
      return
    }
  }
  if (to.meta.publicPage || to.path === '/' || to.path === '/market') {
    next()
    return
  }
  if (!token) {
    next('/')
    return
  }
  next()
})

export default router
