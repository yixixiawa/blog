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
  // 表单验证
  if (!formRef.value) return;
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        // 调用登录方法
        const response = await user.login(form.username, form.password);
        
        // 根据后端状态码判断登录结果
        // 后端 LoginStatusCode.SUCCESS 的 code 是 200
        if (response.code === 200) {
          // 登录成功，存储用户信息
          userStore.setUserData(response.data.token, response.data.user);
          ElMessage.success(response.message); // 显示成功消息
          router.push('/backside');
        } else {
          // 登录失败，显示错误信息
          ElMessage.error(response.message);
        }
      } catch (error: any) {
        // 捕获网络错误或其他异常
        ElMessage.error(error.message || '登录失败，请稍后重试');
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