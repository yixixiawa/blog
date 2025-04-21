import apiClient from "@/script/axios";

export default {
  // 登录
  login(username: string, password: string) {
    return apiClient.post('/user/login', { username, password });
  },
  
  // 注册
  register(data: { username: string; password: string }) {
    return apiClient.post('/user/register', data);
  },
  
  // 退出登录
  logout() {
    // 不需要传递认证头
    return apiClient.post('/user/logout', {}, {
      headers: { 'Authorization': '' }
    });
  },
  
  // 获取用户信息
  getUserInfo() {
    return apiClient.get('/user/info');
  }
};