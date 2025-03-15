import axios, { type AxiosInstance } from 'axios';
import { ElMessage } from 'element-plus';
import router from './router';

// Create an Axios instance with a base URL
const apiClient: AxiosInstance = axios.create({
    baseURL: 'http://127.0.0.1:8080/api',
    headers: {
        'Content-Type': 'application/json',
    },
});

// 添加请求拦截器
apiClient.interceptors.request.use(config => {
    const token = localStorage.getItem('token');
    if (token) {
        config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
}, error => {
    return Promise.reject(error);
});

// 添加响应拦截器
apiClient.interceptors.response.use(
    response => response,
    error => {
        if (error.response?.status === 401) {
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            router.push('/login');
            ElMessage.error('登录已过期，请重新登录');
        }
        return Promise.reject(error);
    }
);

export default apiClient;