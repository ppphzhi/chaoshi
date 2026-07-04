import Vue from 'vue'
import VueRouter from 'vue-router'
import Login from '../views/Login.vue'
import Market from '../views/Market.vue'
import Publish from '../views/Publish.vue'
import Mine from '../views/Mine.vue'
import Admin from '../views/Admin.vue'

Vue.use(VueRouter)

const router = new VueRouter({
  routes: [
    { path: '/login', component: Login },
    { path: '/', component: Market },
    { path: '/publish', component: Publish },
    { path: '/mine', component: Mine },
    { path: '/admin', component: Admin }
  ]
})

router.beforeEach((to, from, next) => {
  if (to.path !== '/login' && !localStorage.getItem('token')) {
    next('/login')
    return
  }
  next()
})

export default router
