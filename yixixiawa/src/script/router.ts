import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';
import home from "@/view/Home.vue";
import Detail from "@/view/Detail.vue";
import user from "@/view/backside/user.vue";
import backside from "@/view/backside/backsidepage.vue";
import article from "@/view/backside/article.vue";
import { ElMessage } from 'element-plus';

// 公共路由
const publicRoutes: RouteRecordRaw[] = [
  {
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
  },
  {
    path: '/backside',
    name: 'backside',
    component: backside,
  }
];

// 需要权限的路由
const privateRoutes: RouteRecordRaw[] = [
  {
    path: '/backside',
    name: 'backside',
    component: backside,
    meta: { requiresAuth: true },
    children: [
      {
        path: 'article',
        name: 'article',
        component: article,
        meta: { requiresAuth: true }
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes: publicRoutes
});

// 全局前置守卫
router.beforeEach(async (to, _from, next) => {
  const token = localStorage.getItem('token');

  // 检查是否需要认证
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!token) {
      ElMessage.warning('请先登录');
      next('/login');
    } else {
      // 如果路由还没有被添加，动态添加
      if (!router.hasRoute('backside')) {
        privateRoutes.forEach(route => {
          router.addRoute(route);
        });
        // 触发重定向
        next(to.fullPath);
      } else {
        next();
      }
    }
  } else {
    // 如果是访问登录页面且已经有token，重定向到后台
    if (to.path === '/login' && token) {
      next('/backside');
    } else {
      next();
    }
  }
});

// 登录成功后添加路由的函数
export const addPrivateRoutes = () => {
  privateRoutes.forEach(route => {
    if (!router.hasRoute(route.name as string)) {
      router.addRoute(route);
    }
  });
};

// 退出登录时清除动态路由的函数
export const removePrivateRoutes = () => {
  privateRoutes.forEach(route => {
    if (router.hasRoute(route.name as string)) {
      router.removeRoute(route.name as string);
    }
  });
};

export default router;