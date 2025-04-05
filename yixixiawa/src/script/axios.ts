import axios, { type AxiosInstance } from 'axios';

// Create an Axios instance with a base URL
const apiClient: AxiosInstance = axios.create({
    baseURL: 'http://127.0.0.1:8080/api',
    headers: {
        'Content-Type': 'application/json',
    },
    // 添加跨域支持
    withCredentials: false,
    timeout: 10000,
});

// 添加请求拦截器
apiClient.interceptors.request.use(
    config => {
        console.log('Request config:', config);
        return config;
    },
    error => {
        console.error('Request error:', error);
        return Promise.reject(error);
    }
);

// 添加响应拦截器
apiClient.interceptors.response.use(
    response => {
        console.log('Response:', response);
        return response;
    },
    error => {
        console.error('Response error:', error);
        return Promise.reject(error);
    }
);

export default apiClient;