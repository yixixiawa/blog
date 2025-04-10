// // 添加请求拦截器
// apiClient.interceptors.request.use(
//     config => {
//         console.log('Request config:', config);
//         return config;
//     },
//     error => {
//         console.error('Request error:', error);
//         return Promise.reject(error);
//     }
// );

// // 添加响应拦截器
// apiClient.interceptors.response.use(
//     response => {
//         console.log('Response:', response);
//         return response;
//     },
//     error => {
//         console.error('Response error:', error);
//         return Promise.reject(error);
//     }
// );

import axios from 'axios';

const apiClient = axios.create({
  baseURL: 'http://localhost:8080/api', // 后端API基础URL，根据实际情况修改
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器 - 添加token
apiClient.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  error => Promise.reject(error)
);

// 响应拦截器 - 直接返回data部分
apiClient.interceptors.response.use(
  response => {
    // 响应成功，直接返回后端的响应数据（Result对象）
    return response.data;
  },
  error => {
    // 处理不同的错误状态
    if (error.response) {
      // 服务器响应了，但状态码不在2xx范围
      console.error('API错误:', error.response.data);
      return Promise.reject(error.response.data);
    } else if (error.request) {
      // 请求发出但没收到响应
      console.error('网络错误:', error.request);
      return Promise.reject(new Error('网络错误，请检查您的连接'));
    } else {
      // 请求设置触发的错误
      console.error('请求错误:', error.message);
      return Promise.reject(error);
    }
  }
);

export default apiClient;