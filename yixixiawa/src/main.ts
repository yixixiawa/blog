import { createApp } from "vue";
import { createPinia } from "pinia";
import "./style.css"
import App from "./App.vue";
import router from "./script/router.ts";
// 手动导入 Element Plus 和样式以确保提示弹窗正常工作
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

const pinia = createPinia();
const app = createApp(App);
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 需要先使用再挂载
app.use(router);
app.use(ElementPlus); // 使用 Element Plus
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}
app.use(pinia);
app.mount("#app");
