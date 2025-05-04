import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';
import home from "@/view/Home.vue";
import Detail from "@/view/Detail.vue";
import user from "@/view/backside/user.vue";
import backside from "@/view/backside/backsidepage.vue";
import article from "@/view/backside/article.vue";
import tagsmanager from "@/view/backside/TagManagement.vue"
import { ElMessage } from 'element-plus';
import axios from 'axios';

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
        path: '',
        name: 'backsideDefault',  // 添加名称解决警告
        redirect: { name: 'articlemanager' }
      },
      {
        path: 'articlemanager',
        name: 'articlemanager',
        component: article,
        meta: { requiresAuth: true }
      },{
        path:'tagsmanager',
        name:'tagsmanager',
        component:tagsmanager,
        meta: { title: '标签管理', requiresAuth: true }
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes: [...publicRoutes, ...privateRoutes]
});

// 全局前置守卫
router.beforeEach(async (to, _from, next) => {
  const token = localStorage.getItem('auth_token');
  
  // 检查路由是否存在
  if (to.matched.length === 0) {
    ElMessage.error('页面不存在');
    next('/');
    return;
  }

  // 检查是否需要认证
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!token) {
      ElMessage.warning('请先登录');
      next('/login');
      return;
    } 
    
    // 验证token有效性 - 简化逻辑，避免阻止登录
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    next(); // 直接放行，后续API请求会验证权限
  } else {
    // 处理不需要认证的路由
    if (to.path === '/login' && token) {
      // 如果已登录又访问登录页，重定向到后台
      next('/backside');
    } else {
      // 其他情况正常放行
      next();
    }
  }
});

// 登录成功后添加权限路由的函数
export const addPrivateRoutes = () => {
  // 已经在创建路由时添加了所有路由，这里只进行页面刷新
  router.replace(router.currentRoute.value.fullPath);
};

// 退出登录时清除路由和认证信息
export const removePrivateRoutes = () => {
  // 清除所有认证相关信息
  localStorage.removeItem('auth_token');
  localStorage.removeItem('user_info');
  
  // 清除请求头中的授权信息
  delete axios.defaults.headers.common['Authorization'];
};

export default router;