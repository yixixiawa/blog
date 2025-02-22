import home from "@/view/Home.vue";
import Detail from "@/view/Detail.vue";
import { createRouter, createWebHistory } from "vue-router";


const routes: any = [{
  path: "/",
  name: "Home",
  component: home,
},
{
  path: "/Detail",
  name: "Detail",
  component: Detail,
}
];

const router = createRouter({
  history: createWebHistory(),
  routes: routes,
});

export default router;