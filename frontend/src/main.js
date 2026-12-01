import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './style/theme.css'
import App from './App.vue'
import router from './router'
import { useUserStore } from '@/store/user'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.use(ElementPlus)

// ✅ 初始化用户信息（页面刷新时从token恢复）
const userStore = useUserStore()
userStore.initUserInfo()

app.mount('#app')