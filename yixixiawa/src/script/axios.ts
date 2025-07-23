import axios from "axios";
import { ElMessage } from 'element-plus';
import router from './router';

// 创建axios实例
const apiClient = axios.create({
  baseURL: "/api",
  timeout: 10000,
  headers: {
    "Content-Type": "application/json",
    "Accept": "application/json"
  }
});

// 请求拦截器 - 添加认证token
apiClient.interceptors.request.use(
  (config) => {
    // 登录请求不添加token
    if (config.url === '/user/login' || config.url === '/user/register') {
      return config;
    }

    const token = localStorage.getItem('auth_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器 - 处理常见错误
apiClient.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    // 忽略登录相关请求和标签相关请求的错误处理，让具体的服务处理
    const isAuthRequest = error.config && (error.config.url === '/user/login' || error.config.url === '/user/register');
    const isTagRequest = error.config && error.config.url && error.config.url.includes('/tag');

    if (isAuthRequest || isTagRequest) {
      return Promise.reject(error);
    }

    if (error.response) {
      switch (error.response.status) {
        case 401:
          ElMessage.error('未授权，请重新登录');
          localStorage.removeItem('auth_token');
          localStorage.removeItem('user_info');
          router.push('/login');
          break;
        case 403:
          ElMessage.error('权限不足，无法访问');
          // 不要自动清除token，让用户自己决定是否退出
          break;
        case 404:
          ElMessage.error('请求的资源不存在');
          break;
        case 500:
          ElMessage.error('服务器错误，请稍后再试');
          break;
        default:
          ElMessage.error(`请求错误: ${error.response.status}`);
      }
    } else if (error.request) {
      ElMessage.error('无法连接到服务器，请检查网络连接');
    } else {
      ElMessage.error(`请求配置错误: ${error.message}`);
    }
    return Promise.reject(error);
  }
);

export default apiClient;