import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'
import './style.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

app.use(pinia)
app.use(router)

// 全局错误拦截
app.config.errorHandler = (err, vm, info) => {
  console.error('[Vue Global Error]:', err, info)
  ElMessage.error('系统发生未知错误，请刷新重试或联系管理员')
}

// 全局注册所有 Element Plus 的图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册 v-reveal 视口交叉观察器指令 (用于滚动动效)
app.directive('reveal', {
  mounted(el) {
    el.classList.add('reveal-item')
    const observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          el.classList.add('is-visible')
          observer.unobserve(el) // 动画只执行一次
        }
      })
    }, { threshold: 0.1 })
    observer.observe(el)
  }
})

app.mount('#app')
