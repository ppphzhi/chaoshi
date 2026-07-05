import Vue from 'vue'
import App from './App.vue'
import router from './router'
import './styles.css'
import installInteractions from './interactions'

Vue.config.productionTip = false
installInteractions(router)

new Vue({
  router,
  render: h => h(App)
}).$mount('#app')
