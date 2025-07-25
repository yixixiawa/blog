<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <h2 class="login-title">{{ activeTab === 'login' ? '用户登录' : '用户注册' }}</h2>
      </template>
      <!-- 标签页切换 -->
      <el-tabs v-model="activeTab" class="auth-tabs" @tab-change="handleTabChange">
        <el-tab-pane label="登录" name="login">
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
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-position="top"
            @submit.prevent="handleRegister">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="registerForm.username" placeholder="请输入用户名" prefix-icon="User" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="registerForm.email" placeholder="请输入邮箱" prefix-icon="Message" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock"
                show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码" prefix-icon="Lock"
                show-password />
            </el-form-item>
            <el-form-item>
              <el-button @click="register" type="primary" native-type="submit" class="submit-btn"
                :loading="registerLoading">
                注册
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import user from '@/script/user';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import type { FormInstance } from 'element-plus';
import { useUserStore } from '@/script/store';

// 表单验证规则接口
interface FormRules {
  [key: string]: Array<{
    required?: boolean;
    message: string;
    trigger: string;
    min?: number;
    max?: number;
    validator?: (rule: any, value: any, callback: any) => void;
  }>;
}

// 创建表单引用和状态
const loginFormRef = ref<FormInstance>();
const registerFormRef = ref<FormInstance>();
const loginLoading = ref(false);
const registerLoading = ref(false);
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

// 登录表单数据
const loginForm = reactive({
  username: '',
  password: ''
});

// 注册表单数据
const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
});

// 登录表单验证规则
const loginRules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ]
});

// 注册表单验证规则
const registerRules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    {
      required: true,
      message: '请输入正确的邮箱地址',
      trigger: 'blur',
      validator: (rule: any, value: any, callback: any) => {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(value)) {
          callback(new Error('请输入正确的邮箱格式'));
        } else {
          callback();
        }
      }
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      required: true,
      message: '两次密码输入不一致',
      trigger: 'blur',
      validator: (rule: any, value: any, callback: any) => {
        if (value !== registerForm.password) {
          callback(new Error('两次密码输入不一致'));
        } else {
          callback();
        }
      }
    }
  ]
});

// 标签页切换处理
const handleTabChange = (tabName: string | number) => {
  activeTab.value = String(tabName);
  // 切换标签页时清空表单
  if (String(tabName) === 'login') {
    loginForm.username = '';
    loginForm.password = '';
  } else {
    registerForm.username = '';
    registerForm.email = '';
    registerForm.password = '';
    registerForm.confirmPassword = '';
  }
};

// 登录方法
const login = async () => {
  if (!loginFormRef.value) return;

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loginLoading.value = true;
      try {
        // 使用更新后的user服务进行登录
        const userData = await user.login({
          username: loginForm.username,
          password: loginForm.password
        });

        // 登录成功，更新store并跳转
        userStore.setUserData(userData.token, userData.user);
        router.push('/backside');
      } catch (error: any) {
        console.error('登录失败:', error);
        // 错误处理已经在user服务中完成，这里可以进行额外的UI处理
        // 例如：清空密码字段，聚焦到用户名字段等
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

// 注册方法
const register = async () => {
  if (!registerFormRef.value) return;

  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      registerLoading.value = true;
      try {
        // 使用user服务进行注册
        const userData = await user.register({
          username: registerForm.username,
          email: registerForm.email,
          password: registerForm.password
        });
        // 注册成功，更新store并跳转
        userStore.setUserData(userData.token, userData.user);
        router.push('/backside');
      } catch (error: any) {
        console.error('注册失败:', error);
        // 错误处理已经在user服务中完成，这里进行额外的UI处理
        // 如果是用户名或邮箱重复，清空相关字段
        if (error.response && error.response.data && error.response.data.message) {
          const errorMsg = error.response.data.message.toLowerCase();
          if (errorMsg.includes('username') || errorMsg.includes('用户名')) {
            registerForm.username = '';
          }
          if (errorMsg.includes('email') || errorMsg.includes('邮箱')) {
            registerForm.email = '';
          }
        }
      } finally {
        registerLoading.value = false;
      }
    } else {
      ElMessage.error('请正确填写注册信息');
    }
  });
};

// 处理登录表单提交
const handleLogin = () => {
  login();
};

// 处理注册表单提交
const handleRegister = () => {
  register();
};
</script>
<style lang="sass">
@use '@/sass/user.sass'
</style>