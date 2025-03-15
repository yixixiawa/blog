import apiClient from './axios';

interface UserData {
    username: string;
    password: string;
}

// 用户API接口
const user = {
    // 登录
    login(data: UserData) {
        return apiClient.post('/user/login', data);
    },

    // 注册
    register(data: UserData) {
        return apiClient.post('/user/register', data);
    },

    // 登出
    logout() {
        return apiClient.post('/user/logout');
    }
};

export default user;