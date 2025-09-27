<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <h2 class="login-title">{{ activeTab === 'login' ? '用户登录' : '用户注册' }}</h2>
      </template>
      <!-- 标签页切换 -->
      <el-tabs v-model="activeTab" class="auth-tabs" @tab-change="handleTabChange">
        <el-tab-pane label="登录" name="login">
          <LoginForm @switchToRegister="switchToRegister" />
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <RegisterForm @switchToLogin="switchToLogin" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import LoginForm from './components/LoginForm.vue';
import RegisterForm from './components/RegisterForm.vue';
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/script/store';
const activeTab = ref('login');

// 获取用户 store 和路由
const userStore = useUserStore();
const router = useRouter();

// 检查是否已登录
onMounted(() => {
  // 尝试从本地存储恢复用户会话
  const sessionRestored = userStore.restoreUserSession();
  if (sessionRestored) {
    ElMessage.success('已恢复登录状态');
    router.push('/backside');
  }
});



// 标签页切换处理
const handleTabChange = (tabName: string | number) => {
  activeTab.value = String(tabName);
};

// 切换到注册标签页
const switchToRegister = () => {
  activeTab.value = 'register';
};

// 切换到登录标签页
const switchToLogin = () => {
  activeTab.value = 'login';
};
</script>
<style lang="sass">
@use '@/sass/user.sass'

.auth-tabs
  .el-tabs__header
    margin-bottom: 20px
  
  .el-tabs__nav-wrap::after
    display: none
  
  .el-tabs__active-bar
    background-color: #409eff
  
  .el-tabs__item
    font-size: 16px
    color: #666
    
    &.is-active
      color: #409eff
      font-weight: 600
</style>