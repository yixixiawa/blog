import axios from 'axios';

// 创建 axios 实例
const apiClient = axios.create({
  baseURL: '/api', // 使用相对路径，由Vite代理处理
  timeout: 10000
});

// 请求拦截器 - 添加 token 到请求头
apiClient.interceptors.request.use(
  config => {
    const token = localStorage.getItem('auth_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器 - 处理常见错误
apiClient.interceptors.response.use(
  response => {
    // 直接返回响应数据，而不是整个响应对象
    return response.data;
  },
  error => {
    // 处理 401 错误（未授权）
    if (error.response && error.response.status === 401) {
      console.log('未授权或登录已过期');
      localStorage.removeItem('auth_token');
      localStorage.removeItem('user_info');
      // 这里可以添加重定向到登录页的逻辑，例如：
      // window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;