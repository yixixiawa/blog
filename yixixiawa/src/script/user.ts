import apiClient from "./axios";
import router from "./router";
import { ElMessage } from 'element-plus';

interface UserCredentials {
  username: string;
  password: string;
}

interface RegisterCredentials {
  username: string;
  email: string;
  password: string;
}

interface UserResponse {
  token: string;
  user: any;
}

const UserService = {
  // 用户登录
  async login(credentials: UserCredentials) {
    try {
      // 登录时不应该附加Authorization头，所以这里使用原始axios
      const response = await apiClient.post('/user/login', credentials);

      if (response.data && response.data.code === 200 && response.data.data) {
        const { token, user } = response.data.data;

        // 保存token和用户信息
        localStorage.setItem('auth_token', token);
        localStorage.setItem('user_info', JSON.stringify(user));

        // 设置全局Authorization头
        apiClient.defaults.headers.common['Authorization'] = `Bearer ${token}`;

        ElMessage.success('登录成功');
        return { token, user };
      } else {
        const errorMsg = response.data.message || '登录失败';
        ElMessage.error(errorMsg);
        throw new Error(errorMsg);
      }
    } catch (error: any) {
      console.error('登录错误:', error);
      const errorMsg = error.response?.data?.message || '登录失败，请检查网络连接';
      ElMessage.error(errorMsg);
      throw error;
    }
  },

  // 用户注册
  async register(credentials: RegisterCredentials): Promise<UserResponse> {
    try {
      const response = await apiClient.post('/user/register', credentials);

      if (response.data && response.data.code === 200 && response.data.data) {
        const { token, user } = response.data.data;

        // 保存token和用户信息
        localStorage.setItem('auth_token', token);
        localStorage.setItem('user_info', JSON.stringify(user));

        // 设置全局Authorization头
        apiClient.defaults.headers.common['Authorization'] = `Bearer ${token}`;

        ElMessage.success('注册成功');
        return { token, user };
      } else {
        const errorMsg = response.data.message || '注册失败';
        ElMessage.error(errorMsg);
        throw new Error(errorMsg);
      }
    } catch (error: any) {
      console.error('注册错误:', error);
      const errorMsg = error.response?.data?.message || '注册失败，请检查网络连接';
      ElMessage.error(errorMsg);
      throw error;
    }
  },

  // 用户登出
  async logout() {
    try {
      // 即使后端请求失败，也要清除本地存储
      const token = localStorage.getItem('auth_token');
      if (token) {
        try {
          await apiClient.post('/user/logout');
        } catch (e) {
          console.warn('后端登出请求失败，但会继续前端登出');
        }
      }

      // 清除本地存储和请求头
      localStorage.removeItem('auth_token');
      localStorage.removeItem('user_info');
      delete apiClient.defaults.headers.common['Authorization'];

      ElMessage.success('已成功退出登录');
      router.push('/login');
      return true;
    } catch (error) {
      console.error('登出错误:', error);
      ElMessage.warning('登出过程中遇到问题，但已完成登出');
      router.push('/login');
      return false;
    }
  },

  // 检查是否已登录
  isLoggedIn() {
    return !!localStorage.getItem('auth_token');
  },

  // 获取当前用户信息
  getCurrentUser() {
    const userInfo = localStorage.getItem('user_info');
    return userInfo ? JSON.parse(userInfo) : null;
  }
};

export default UserService;