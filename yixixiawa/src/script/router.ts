import home from "@/view/Home.vue";
import Detail from "@/view/Detail.vue";
import userlogin from "@/view/userlogin.vue";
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
},
  {
    path: '/login',
    name: 'login',
    component: userlogin,
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes: routes,
});

export default router;