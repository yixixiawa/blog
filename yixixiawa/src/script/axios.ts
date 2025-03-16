import axios, { type AxiosInstance } from 'axios';
import { ElMessage } from 'element-plus';
import router from './router';
import { useUserStore } from '@/store/userstore';

// Create an Axios instance with a base URL
const apiClient: AxiosInstance = axios.create({
    baseURL: 'http://127.0.0.1:8080/api',
    headers: {
        'Content-Type': 'application/json',
    },
});

// 添加请求拦截器
apiClient.interceptors.request.use(config => {
    // 直接从 localStorage 获取 token
    // 这样即使在组件外部也能访问到 token
    const token = localStorage.getItem('auth_token');
    if (token) {
        config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
}, error => {
    return Promise.reject(error);
});

// 添加响应拦截器
apiClient.interceptors.response.use(
    response => response.data,  // 直接返回响应数据而非整个响应对象
    error => {
        if (error.response?.status === 401) {
            // 401 错误时，使用 Pinia store 清除用户会话
            try {
                // 获取 store 实例并清除会话
                const userStore = useUserStore();
                userStore.clearUserSession();
            } catch (storeError) {
                // 如果 Pinia 尚未初始化或其他错误，回退到直接清除 localStorage
                console.error('Failed to use Pinia store:', storeError);
                localStorage.removeItem('auth_token');
                localStorage.removeItem('user_info');
            }

            router.push('/login');
            ElMessage.error('登录已过期，请重新登录');
        } else if (error.response) {
            // 处理其他HTTP错误
            const message = error.response.data?.message || '请求出错';
            ElMessage.error(message);
        } else {
            // 处理网络错误
            ElMessage.error('网络错误，请检查您的连接');
        }
        return Promise.reject(error);
    }
);

export default apiClient;