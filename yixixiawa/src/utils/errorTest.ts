// 测试各种错误场景的工具函数
import apiClient from '@/script/axios';

export const testErrorScenarios = {
    // 模拟Redis连接错误
    async testRedisError() {
        try {
            // 这里可以发送一个请求来模拟Redis错误
            const response = await apiClient.post('/test/redis-error');
            return response.data;
        } catch (error) {
            console.log('Redis错误测试:', error);
            throw error;
        }
    },

    // 模拟数据库连接错误
    async testDatabaseError() {
        try {
            const response = await apiClient.post('/test/database-error');
            return response.data;
        } catch (error) {
            console.log('数据库错误测试:', error);
            throw error;
        }
    },

    // 模拟网络超时
    async testTimeoutError() {
        try {
            const response = await apiClient.post('/test/timeout', {}, { timeout: 1000 });
            return response.data;
        } catch (error) {
            console.log('超时错误测试:', error);
            throw error;
        }
    },

    // 模拟用户名密码错误
    async testInvalidCredentials() {
        try {
            const response = await apiClient.post('/user/login', {
                username: 'invalid_user',
                password: 'wrong_password'
            });
            return response.data;
        } catch (error) {
            console.log('无效凭据测试:', error);
            throw error;
        }
    }
};

// 错误类型检测工具
export const errorTypeDetector = {
    isRedisError(error: any): boolean {
        if (!error.response || !error.response.data) return false;
        const message = error.response.data.message?.toLowerCase() || '';
        return message.includes('redis') ||
            message.includes('connection') ||
            message.includes('缓存服务') ||
            message.includes('连接');
    },

    isDatabaseError(error: any): boolean {
        if (!error.response || !error.response.data) return false;
        const message = error.response.data.message?.toLowerCase() || '';
        return message.includes('database') ||
            message.includes('mysql') ||
            message.includes('数据库');
    },

    isNetworkError(error: any): boolean {
        return !error.response && error.request;
    },

    isTimeoutError(error: any): boolean {
        return error.code === 'ECONNABORTED';
    },

    isAuthError(error: any): boolean {
        if (!error.response) return false;
        return error.response.status === 401 || error.response.status === 403;
    }
};
