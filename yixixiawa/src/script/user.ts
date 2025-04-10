import apiClient from './axios';

interface UserData {
    username: string;
    password: string;
}

// 更新接口定义，与后端Result类结构匹配
interface UserResponse {
    code: number;
    message: string;
    data: {
        token: string;
        user: any;
    };
}

// 用户API接口
const user = {
    // 登录
    login(username: string, password: string): Promise<UserResponse> {
        const data = { username, password };
        return apiClient.post('/user/login', data);
    },

    // 注册
    register(data: UserData) {
        return apiClient.post('/user/register', data);
    },

    // 获取用户信息
    getUserInfo() {
        return apiClient.get('/user/info');
    },

    // 登出
    logout() {
        return apiClient.post('/user/logout');
    }
};

export default user;