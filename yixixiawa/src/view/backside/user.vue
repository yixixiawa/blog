<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <h2 class="login-title">用户登录</h2>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="handleSubmit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button @click="login" type="primary" native-type="submit" class="submit-btn" :loading="loading">
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import user from '@/script/user';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { useUserStore } from '@/script/store';

// 创建表单引用和状态
const formRef = ref<FormInstance>();
const loading = ref(false);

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

const form = reactive({
  username: '',
  password: ''
});

const rules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ]
});

// 更新登录方法
const login = async () => {
  if (!formRef.value) return;
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        // 使用更新后的user服务进行登录
        const userData = await user.login({
          username: form.username,
          password: form.password
        });
        
        // 登录成功，更新store并跳转
        userStore.setUserData(userData.token, userData.user);
        router.push('/backside');
      } catch (error: any) {
        console.error('登录失败:', error);
        // 错误处理已经在user服务中完成
      } finally {
        loading.value = false;
      }
    } else {
      ElMessage.error('请填写正确的用户名和密码');
    }
  });
};

// 处理表单提交
const handleSubmit = () => {
  login();
};
</script>
<style lang="sass">
@use '@/sass/user.sass'
</style>