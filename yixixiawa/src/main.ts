import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './script/router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import './style.css'
// 导入全局主题样式
import './sass/_index.sass'
import './utils/apiTest' // 引入API测试
import './utils/contentDebug' // 引入Content API调试工具

const app = createApp(App)
const pinia = createPinia()

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus)

app.mount('#app')