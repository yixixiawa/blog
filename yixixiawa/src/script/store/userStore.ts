import { defineStore } from 'pinia';
import { ref } from 'vue';
import apiClient from '@/script/axios';

interface UserInfo {
    id?: number;
    username: string;
    nickname?: string;
    email?: string;
    // 其他用户信息字段
}

const useUserStore = defineStore('user', () => {
    // 用户令牌
    const token = ref<string>('');

    // 用户信息
    const userInfo = ref<UserInfo | null>(null);

    // 登录状态
    const isLoggedIn = ref(false);

    // 设置 Token 和用户信息
    const setUserData = (newToken: string, newUserInfo: UserInfo) => {
        token.value = newToken;
        userInfo.value = newUserInfo;
        isLoggedIn.value = true;

        // 设置 axios 请求头中的 Authorization
        apiClient.defaults.headers.common['Authorization'] = `Bearer ${newToken}`;

        // 存储到 localStorage 以持久化用户会话
        localStorage.setItem('auth_token', newToken);
        localStorage.setItem('user_info', JSON.stringify(newUserInfo));
    };

    // 从本地存储恢复用户会话
    const restoreUserSession = (): boolean => {
        const storedToken = localStorage.getItem('auth_token');
        const storedUserInfo = localStorage.getItem('user_info');

        if (storedToken && storedUserInfo) {
            token.value = storedToken;
            try {
                userInfo.value = JSON.parse(storedUserInfo);
                isLoggedIn.value = true;
                
                // 恢复 axios 请求头中的 Authorization
                apiClient.defaults.headers.common['Authorization'] = `Bearer ${storedToken}`;
                
                return true;
            } catch (e) {
                // 如果JSON解析失败，清除无效的用户信息
                clearUserSession();
            }
        }
        return false;
    };

    // 清除用户会话
    const clearUserSession = () => {
        token.value = '';
        userInfo.value = null;
        isLoggedIn.value = false;

        // 清除 axios 请求头中的 Authorization
        delete apiClient.defaults.headers.common['Authorization'];

        // 清除本地存储
        localStorage.removeItem('auth_token');
        localStorage.removeItem('user_info');
    };

    return {
        token,
        userInfo,
        isLoggedIn,
        setUserData,
        restoreUserSession,
        clearUserSession
    };
});

export { useUserStore };
export type { UserInfo };
