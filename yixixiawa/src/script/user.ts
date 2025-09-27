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
  verificationCode?: string; // 添加验证码字段
}

interface EmailVerificationRequest {
  email: string;
}

interface EmailCodeVerificationRequest {
  email: string;
  code: string;
}

interface UserResponse {
  token: string;
  user: any;
  registrationSuccess?: boolean; // 可选属性，用于标识注册成功但登录失败的情况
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

      // 详细的错误消息提取和分类
      let errorMsg = '登录失败';

      if (error.response) {
        // 服务器返回了响应
        const { status, data } = error.response;

        if (data && data.message) {
          errorMsg = data.message;

          // 检查是否是Redis相关错误
          if (data.message.toLowerCase().includes('redis') ||
            data.message.toLowerCase().includes('connection') ||
            data.message.includes('连接') ||
            data.message.includes('缓存服务')) {
            errorMsg = '服务暂时不可用，请联系管理员检查Redis服务器状态';
          }
          // 检查是否是数据库相关错误
          else if (data.message.toLowerCase().includes('database') ||
            data.message.toLowerCase().includes('mysql') ||
            data.message.includes('数据库')) {
            errorMsg = '数据库连接异常，请稍后重试或联系管理员';
          }
          // 检查用户名密码错误
          else if (data.message.includes('用户名') || data.message.includes('密码') ||
            data.message.toLowerCase().includes('username') ||
            data.message.toLowerCase().includes('password') ||
            data.message.toLowerCase().includes('invalid credentials')) {
            errorMsg = '用户名或密码错误，请检查后重试';
          }
        } else {
          // 根据HTTP状态码提供更准确的错误信息
          switch (status) {
            case 400:
              errorMsg = '请求参数错误，请检查用户名和密码格式';
              break;
            case 401:
              errorMsg = '用户名或密码错误';
              break;
            case 403:
              errorMsg = '账户被禁用，请联系管理员';
              break;
            case 500:
              errorMsg = '服务器内部错误，可能是Redis或数据库连接问题';
              break;
            case 502:
            case 503:
              errorMsg = '服务暂时不可用，请稍后重试';
              break;
            default:
              errorMsg = `登录失败 (错误代码: ${status})`;
          }
        }
      } else if (error.request) {
        // 请求发出但没有收到响应
        errorMsg = '无法连接到服务器，请检查网络连接';
      } else if (error.code === 'ECONNABORTED') {
        // 请求超时
        errorMsg = '请求超时，请检查网络连接或稍后重试';
      } else if (error.message) {
        // 其他错误
        errorMsg = `登录失败: ${error.message}`;
      }

      ElMessage.error(errorMsg);
      throw error;
    }
  },

  // 用户注册
  async register(credentials: RegisterCredentials): Promise<UserResponse> {
    try {
      console.log('发送注册请求:', credentials); // 调试日志
      const response = await apiClient.post('/user/register', credentials);
      console.log('注册响应:', response); // 调试日志

      // 注册成功状态码是201(Created)
      if (response.data && response.data.code === 201) {
        ElMessage.success(response.data.message || '注册成功，请登录');

        // 注册成功后，可以选择自动登录或者让用户手动登录
        // 这里我们自动调用登录接口
        try {
          const loginResponse = await this.login({
            username: credentials.username,
            password: credentials.password
          });
          return loginResponse;
        } catch (loginError) {
          // 如果自动登录失败，提示用户手动登录
          ElMessage.warning('注册成功，请手动登录');
          throw new Error('REGISTRATION_SUCCESS_LOGIN_FAILED');
        }
      } else {
        const errorMsg = response.data.message || '注册失败';
        ElMessage.error(errorMsg);
        throw new Error(errorMsg);
      }
    } catch (error: any) {
      console.error('注册错误:', error);

      // 如果是注册成功但自动登录失败，不要显示为错误
      if (error.message === 'REGISTRATION_SUCCESS_LOGIN_FAILED') {
        // 返回一个特殊的响应，让调用者知道注册成功了
        return { token: '', user: null, registrationSuccess: true };
      }

      // 详细的错误消息提取和分类
      let errorMsg = '注册失败';

      if (error.response) {
        // 服务器返回了响应
        const { status, data } = error.response;

        if (data && data.message) {
          errorMsg = data.message;

          // 检查是否是Redis相关错误
          if (data.message.toLowerCase().includes('redis') ||
            data.message.toLowerCase().includes('connection') ||
            data.message.includes('连接') ||
            data.message.includes('缓存服务')) {
            errorMsg = '服务暂时不可用，请联系管理员检查Redis服务器状态';
          }
          // 检查是否是数据库相关错误
          else if (data.message.toLowerCase().includes('database') ||
            data.message.toLowerCase().includes('mysql') ||
            data.message.includes('数据库')) {
            errorMsg = '数据库连接异常，请稍后重试或联系管理员';
          }
          // 检查用户已存在错误
          else if (data.message.includes('已存在') || data.message.includes('already exists') ||
            data.message.toLowerCase().includes('duplicate')) {
            errorMsg = '用户名或邮箱已被注册，请使用其他用户名或邮箱';
          }
        } else {
          // 根据HTTP状态码提供更准确的错误信息
          switch (status) {
            case 400:
              errorMsg = '请求参数错误，请检查注册信息格式';
              break;
            case 409:
              errorMsg = '用户名或邮箱已被注册';
              break;
            case 422:
              errorMsg = '注册信息格式不正确，请检查邮箱格式和密码长度';
              break;
            case 500:
              errorMsg = '服务器内部错误，可能是Redis或数据库连接问题';
              break;
            case 502:
            case 503:
              errorMsg = '服务暂时不可用，请稍后重试';
              break;
            default:
              errorMsg = `注册失败 (错误代码: ${status})`;
          }
        }
      } else if (error.request) {
        // 请求发出但没有收到响应
        errorMsg = '无法连接到服务器，请检查网络连接';
      } else if (error.code === 'ECONNABORTED') {
        // 请求超时
        errorMsg = '请求超时，请检查网络连接或稍后重试';
      } else if (error.message) {
        // 其他错误
        errorMsg = `注册失败: ${error.message}`;
      }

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
  },

  // 发送邮箱验证码
  async sendVerificationCode(email: string) {
    try {
      const response = await apiClient.post('/user/send-verification-code', { email });

      if (response.data && response.data.code === 200) {
        ElMessage.success(response.data.message || '验证码已发送，请查收邮件');
        return true;
      } else {
        const errorMsg = response.data.message || '发送验证码失败';
        ElMessage.error(errorMsg);
        return false;
      }
    } catch (error: any) {
      console.error('发送验证码错误:', error);
      let errorMsg = '发送验证码失败';

      if (error.response && error.response.data) {
        errorMsg = error.response.data.message || errorMsg;

        // 特定错误处理
        if (errorMsg.includes('邮箱格式')) {
          errorMsg = '邮箱格式不正确，请检查后重试';
        } else if (errorMsg.includes('已被注册')) {
          errorMsg = '该邮箱已被注册，请使用其他邮箱';
        } else if (errorMsg.includes('频繁')) {
          errorMsg = '发送过于频繁，请稍后重试';
        }
      }

      ElMessage.error(errorMsg);
      return false;
    }
  },

  // 验证邮箱验证码
  async verifyEmailCode(email: string, code: string) {
    try {
      const response = await apiClient.post('/user/verify-email-code', { email, code });

      if (response.data && response.data.code === 200) {
        ElMessage.success(response.data.message || '邮箱验证成功');
        return true;
      } else {
        const errorMsg = response.data.message || '验证码验证失败';
        ElMessage.error(errorMsg);
        return false;
      }
    } catch (error: any) {
      console.error('验证码验证错误:', error);
      let errorMsg = '验证码验证失败';

      if (error.response && error.response.data) {
        errorMsg = error.response.data.message || errorMsg;

        // 特定错误处理
        if (errorMsg.includes('错误') || errorMsg.includes('过期')) {
          errorMsg = '验证码错误或已过期，请重新获取';
        }
      }

      ElMessage.error(errorMsg);
      return false;
    }
  }
};

export default UserService;