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
          <el-button type="primary" native-type="submit" class="submit-btn" :loading="loading">
            登录
          </el-button>
          <el-button type="text" @click="handleRegister">注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import user from '@/script/user';
import router from "@/script/router";
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';

const formRef = ref<FormInstance>();
const loading = ref(false);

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

const handleSubmit = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        const response = await user.login(form);
        if (response.data.code === 200) {
          ElMessage({
            type: 'success',
            message: '登录成功',
            duration: 2000
          });
          localStorage.setItem('token', response.data.data.token);
          localStorage.setItem('user', JSON.stringify(response.data.data.user));
          await router.push('/backside');
        } else {
          ElMessage({
            type: 'error',
            message: response.data.message || '登录失败',
            duration: 2000
          });
        }
      } catch (error: any) {
        ElMessage({
          type: 'error',
          message: error.response?.data?.message || '登录失败，请检查网络连接',
          duration: 2000
        });
      } finally {
        loading.value = false;
      }
    }
  });
};

const handleRegister = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        const response = await user.register(form);
        if (response.data.code === 200) {
          ElMessage({
            type: 'success',
            message: '注册成功，请登录',
            duration: 2000
          });
        } else {
          ElMessage({
            type: 'error',
            message: response.data.message || '注册失败',
            duration: 2000
          });
        }
      } catch (error: any) {
        ElMessage({
          type: 'error',
          message: error.response?.data?.message || '注册失败，请检查网络连接',
          duration: 2000
        });
      } finally {
        loading.value = false;
      }
    }
  });
};
</script>

<style lang="sass">
@use '@/sass/user.sass'
</style>