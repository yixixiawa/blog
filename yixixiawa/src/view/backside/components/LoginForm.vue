<template>
    <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" label-position="top"
        @submit.prevent="handleLogin">
        <el-form-item label="用户名" prop="username">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock"
                show-password />
        </el-form-item>
        <el-form-item>
            <el-button @click="login" type="primary" native-type="submit" class="submit-btn" :loading="loginLoading">
                登录
            </el-button>
        </el-form-item>
        <el-form-item>
            <div class="register-link">
                还没有账号？
                <el-link type="primary" @click="$emit('switchToRegister')">立即注册</el-link>
            </div>
        </el-form-item>
    </el-form>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import user from '@/script/user';
import { ElMessage } from 'element-plus';
import type { FormInstance } from 'element-plus';
import { useUserStore } from '@/script/store';
import { useRouter } from 'vue-router';

const loginFormRef = ref<FormInstance>();
const loginLoading = ref(false);
const loginForm = reactive({
    username: '',
    password: ''
});
const loginRules = reactive({
    username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
    ]
});
const userStore = useUserStore();
const router = useRouter();

const login = async () => {
    if (!loginFormRef.value) return;
    await loginFormRef.value.validate(async (valid) => {
        if (valid) {
            loginLoading.value = true;
            try {
                const userData = await user.login({
                    username: loginForm.username,
                    password: loginForm.password
                });
                userStore.setUserData(userData.token, userData.user);
                router.push('/backside');
            } catch (error: any) {
                console.error('登录失败:', error);
                loginForm.password = '';
                setTimeout(() => {
                    const usernameInput = document.querySelector('input[placeholder="请输入用户名"]');
                    if (usernameInput) {
                        (usernameInput as HTMLInputElement).focus();
                    }
                }, 100);
            } finally {
                loginLoading.value = false;
            }
        } else {
            ElMessage.error('请填写正确的用户名和密码');
        }
    });
};

const handleLogin = () => {
    login();
};
</script>

<style lang="sass" scoped>
.register-link
  text-align: center
  margin-top: 10px
  color: #666
  font-size: 14px
</style>
