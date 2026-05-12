import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import VueApexCharts from 'vue3-apexcharts'
import { initAuth } from './auth'
import './assets/main.css'

initAuth(() => {
  const app = createApp(App)
  app.use(router)
  app.use(VueApexCharts)
  app.mount('#app')
})