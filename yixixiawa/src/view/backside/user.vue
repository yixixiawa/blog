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
<<<<<<< HEAD
=======
          <el-button type="info" @click="handleRegister">注册</el-button>
>>>>>>> 545df5622ebab9ea598d250a91004f81e57fad2e
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import user from '@/script/user';
import router from "@/script/router";
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { useUserStore } from '@/store/userstore'; // 添加这一行导入 userStore

// 创建表单引用和状态
const formRef = ref<FormInstance>();
const loading = ref(false);

// 获取用户 store
const userStore = useUserStore();

// 检查是否已登录
onMounted(() => {
  // 尝试从本地存储恢复用户会话
  const sessionRestored = userStore.restoreUserSession();
  if (sessionRestored) {
    ElMessage.success('已恢复登录状态');
    router.push('/dashboard');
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

const login = async () => {
<<<<<<< HEAD
  // 表单验证
  await formRef.value?.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        // 调用登录方法
        const response = await user.login(form.username, form.password);
        if (response.code === 200) {
          // 登录成功，存储用户信息
          userStore.setUser(response.data);
          ElMessage.success(response.message);
          router.push('/backside');
        } else {
          ElMessage.error(response.message);
        }
      } catch (error) {
        ElMessage.error('登录失败，请稍后重试');
      } finally {
        loading.value = false;
      }
    } else {
      ElMessage.error('请填写正确的用户名和密码');
    }
  });
}
=======
  if (!formRef.value) return;

  try {
    // 表单校验
    await formRef.value.validate();

    // 设置加载状态
    loading.value = true;

    // 登录请求
    const loginRes = await user.login(form);

    // 检查响应
    if (loginRes.code !== 200) {
      throw new Error(loginRes.message || '登录失败');
    }

    // 从响应中提取 token 和用户信息
    const { token, user: userInfo } = loginRes.data;

    // 使用 Pinia 存储用户数据
    userStore.setUserData(token, userInfo);

    // 登录成功
    ElMessage.success('登录成功');

    // 重定向到首页或其他页面
    router.push('/dashboard');
  } catch (error) {
    // 错误处理
    if (error instanceof Error) {
      ElMessage.error(error.message || '登录失败，请重试');
    } else {
      ElMessage.error('表单验证失败，请检查输入');
    }
  } finally {
    // 重置加载状态
    loading.value = false;
  }
};

// 处理注册按钮点击
const handleRegister = () => {
  router.push('/register');
};

>>>>>>> 545df5622ebab9ea598d250a91004f81e57fad2e
// 处理表单提交
const handleSubmit = () => {
  login();
};
</script>
<style lang="sass">
@use '@/sass/user.sass'
</style>