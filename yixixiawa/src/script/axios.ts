import axios from "axios";
import { ElMessage } from 'element-plus';
import router from './router';

// 创建axios实例
// 在创建 axios 实例时添加
const apiClient = axios.create({
  baseURL: process.env.NODE_ENV === 'production' ? 'http://yixixiawa.top' : 'http://127.0.0.1:18800', // 生产环境使用80端口
  timeout: 15000,
  headers: {
    "Content-Type": "application/json",
    "Accept": "application/json"
  },
  validateStatus: function (status) {
    return status >= 200 && status < 300;
  }
});

// 请求拦截器 - 添加认证token
apiClient.interceptors.request.use(
  (config) => {
    // 调试信息
    console.log('Axios request config:', {
      method: config.method,
      url: config.url,
      baseURL: config.baseURL,
      fullURL: `${config.baseURL}${config.url}`,
      headers: config.headers
    });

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
    console.error('Request interceptor error:', error);
    return Promise.reject(error);
  }
);

// 响应拦截器 - 处理常见错误
apiClient.interceptors.response.use(
  (response) => {
    console.log('Axios response:', {
      status: response.status,
      statusText: response.statusText,
      url: response.config.url,
      data: response.data
    });
    return response;
  },
  (error) => {
    console.error('Axios error:', {
      message: error.message,
      status: error.response?.status,
      statusText: error.response?.statusText,
      url: error.config?.url,
      data: error.response?.data
    });

    // 忽略登录相关请求和标签相关请求的错误处理，让具体的服务处理
    const isAuthRequest = error.config && (error.config.url === '/user/login' || error.config.url === '/user/register');
    const isTagRequest = error.config && error.config.url && error.config.url.includes('/tag');

    if (isAuthRequest || isTagRequest) {
      return Promise.reject(error);
    }

    if (error.response) {
      const { status, data } = error.response;

      // 检查是否是服务器内部错误，可能与Redis或数据库相关
      if (status === 500 && data && data.message) {
        if (data.message.toLowerCase().includes('redis') ||
          data.message.toLowerCase().includes('connection') ||
          data.message.includes('连接') ||
          data.message.includes('缓存服务')) {
          ElMessage.error('Redis服务连接异常，请联系管理员');
          return Promise.reject(error);
        } else if (data.message.toLowerCase().includes('database') ||
          data.message.toLowerCase().includes('mysql') ||
          data.message.includes('数据库')) {
          ElMessage.error('数据库连接异常，请联系管理员');
          return Promise.reject(error);
        }
      }

      switch (status) {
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
          ElMessage.error('服务器内部错误，请稍后重试');
          break;
        case 502:
          ElMessage.error('网关错误，服务暂时不可用');
          break;
        case 503:
          ElMessage.error('服务暂时不可用，请稍后重试');
          break;
        default:
          ElMessage.error(`请求错误: ${status}`);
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