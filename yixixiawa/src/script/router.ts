import home from "@/view/Home.vue";
import Detail from "@/view/Detail.vue";
import user from "@/view/backside/user.vue";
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
    component: user,
  },{
    path:'/backside'

  }
];

const router = createRouter({
  history: createWebHistory(),
  routes: routes,
});

export default router;