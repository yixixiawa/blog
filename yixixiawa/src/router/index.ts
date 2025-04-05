import { createRouter, createWebHistory } from 'vue-router';
import Home from '@/view/Home.vue';
import Detail from '@/view/Detail.vue';
import MarkdownTest from '@/components/MarkdownTest.vue';

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/detail',
    name: 'Detail',
    component: Detail
  },
  {
    path: '/markdown-test',
    name: 'MarkdownTest',
    component: MarkdownTest
  }
];

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
});

export default router;