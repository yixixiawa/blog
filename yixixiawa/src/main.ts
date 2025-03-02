import { createApp } from "vue";
import "./style.css"
import App from "./App.vue";
import router from "./script/router.ts";
import ElementPlus from 'element-plus'
const app = createApp(App);



// 需要先使用再挂载
app.use(router);
app.use(ElementPlus)

app.mount("#app");
