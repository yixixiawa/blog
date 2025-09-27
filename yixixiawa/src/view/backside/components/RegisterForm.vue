<template>
    <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-width="100px"
        @submit.prevent="handleRegister">
        <!-- 用户名 -->
        <el-form-item label="用户名" prop="username">
            <el-input v-model="registerForm.username" placeholder="请输入用户名" prefix-icon="User" />
        </el-form-item>

        <!-- 邮箱验证功能 -->
        <el-form-item label="邮箱" prop="email">
            <el-input v-model="registerForm.email" placeholder="请输入邮箱" prefix-icon="Message">
                <template #suffix>
                    <el-button type="text" size="small" :disabled="!isValidEmail || sendingCode || countdown > 0"
                        :loading="sendingCode" @click="sendEmailCode"
                        style="margin-right: 8px; height: 28px; font-size: 12px;">
                        {{ sendingCode ? '发送中...' : countdown > 0 ? `${countdown}秒后重试` : '发送验证码' }}
                    </el-button>
                </template>
            </el-input>
        </el-form-item>

        <el-form-item label="验证码" prop="emailcode">
            <el-input v-model="registerForm.emailcode" placeholder="请输入验证码" prefix-icon="MessageBox" />
        </el-form-item>

        <!-- 密码 -->
        <el-form-item label="密码" prop="password">
            <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock"
                show-password />
        </el-form-item>

        <!-- 确认密码 -->
        <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" prefix-icon="Lock"
                show-password />
        </el-form-item>

        <!-- 注册按钮 -->
        <el-form-item>
            <el-button type="primary" :loading="registering" :disabled="!canRegister" @click="handleRegister"
                style="width: 100%">
                {{ registering ? '注册中...' : '注册' }}
            </el-button>
        </el-form-item>

        <!-- 登录链接 -->
        <el-form-item>
            <div class="login-link">
                已有账号？
                <el-link type="primary" @click="$emit('switchToLogin')">立即登录</el-link>
            </div>
        </el-form-item>
    </el-form>
</template>

<script setup lang="ts">
import { ref, computed, reactive } from 'vue'
import { ElMessage, ElForm } from 'element-plus'
import { useRouter } from 'vue-router'
import UserService from '@/script/user'
import { useUserStore } from '@/script/store'

const router = useRouter()
const userStore = useUserStore()

// 表单引用
const registerFormRef = ref<InstanceType<typeof ElForm>>()
const emailVerificationRef = ref()

// 表单数据
const registerForm = reactive({
    username: '',
    email: '',
    emailcode: '',
    password: '',
    confirmPassword: ''
})

// 状态
const registering = ref(false)
const emailVerified = ref(false)
const sendingCode = ref(false)
const countdown = ref(0)
let countdownTimer: NodeJS.Timeout | null = null

// 表单验证规则
const registerRules = {
    username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' },
        { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
    ],
    email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        {
            validator: (rule: any, value: string, callback: Function) => {
                const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
                if (!emailRegex.test(value)) {
                    callback(new Error('请输入正确的邮箱格式'))
                } else {
                    callback()
                }
            },
            trigger: ['blur', 'change']
        }
    ],
    emailcode: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { len: 6, message: '验证码长度为6位', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
    ],
    confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
        {
            validator: (rule: any, value: string, callback: Function) => {
                if (value !== registerForm.password) {
                    callback(new Error('两次输入的密码不一致'))
                } else {
                    callback()
                }
            },
            trigger: 'blur'
        }
    ]
}

// 计算属性
const isValidEmail = computed(() => {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    return emailRegex.test(registerForm.email)
})

const canRegister = computed(() => {
    return registerForm.username &&
        registerForm.email &&
        registerForm.emailcode &&
        registerForm.password &&
        registerForm.confirmPassword &&
        registerForm.password === registerForm.confirmPassword
})

// 邮箱验证成功回调
const onEmailVerified = (email: string) => {
    emailVerified.value = true
    registerForm.email = email
}

// 邮箱验证失效回调
const onEmailUnverified = () => {
    emailVerified.value = false
}

// 发送验证码
const sendEmailCode = async () => {
    if (!isValidEmail.value) {
        ElMessage.error('请输入正确的邮箱格式')
        return
    }

    sendingCode.value = true
    try {
        await UserService.sendVerificationCode(registerForm.email)
        ElMessage.success('验证码发送成功，请检查邮箱')
        startCountdown()
    } catch (error: any) {
        console.error('发送验证码失败:', error)
        ElMessage.error('验证码发送失败，请稍后重试')
    } finally {
        sendingCode.value = false
    }
}

// 开始倒计时
const startCountdown = () => {
    countdown.value = 60
    countdownTimer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
            if (countdownTimer) {
                clearInterval(countdownTimer)
                countdownTimer = null
            }
        }
    }, 1000)
}

// 处理注册
const handleRegister = async () => {
    if (!registerFormRef.value) return

    try {
        // 表单验证
        await registerFormRef.value.validate()

        // 检查验证码
        if (!registerForm.emailcode) {
            ElMessage.warning('请输入邮箱验证码')
            return
        }

        registering.value = true

        // 调用注册接口
        const result = await UserService.register({
            username: registerForm.username,
            email: registerForm.email,
            password: registerForm.password,
            verificationCode: registerForm.emailcode
        })

        if (result) {
            ElMessage.success('注册成功！')
            userStore.setUserData(result.token, result.user)
            router.push('/backside')
        }
    } catch (error: any) {
        console.error('注册失败:', error)

        // 如果是注册成功但自动登录失败的情况
        if (error.message === 'REGISTRATION_SUCCESS_LOGIN_FAILED') {
            ElMessage.success('注册成功！请手动登录')
            router.push('/login')
        }
    } finally {
        registering.value = false
    }
}
</script>

<style lang="sass" scoped>
.login-link
  text-align: center
  margin-top: 10px
  color: #666
  font-size: 14px

// 邮箱输入框样式优化
.el-input
  :deep(.el-input__suffix)
    padding-right: 12px
    display: flex
    align-items: center
  
  :deep(.el-input__suffix-inner)
    display: flex
    align-items: center
</style>
