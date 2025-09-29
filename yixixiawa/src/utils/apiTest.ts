// API连通性测试工具
export const testAPIConnectivity = async () => {
    const baseURL = process.env.NODE_ENV === 'production' ? 'http://yixixiawa.top' : 'http://127.0.0.1:18800';

    console.log('Testing API connectivity...');
    console.log('Environment:', process.env.NODE_ENV);
    console.log('Base URL:', baseURL);

    // 测试基本连通性
    try {
        const healthResponse = await fetch(`${baseURL}/actuator/health`);
        console.log('Health check response status:', healthResponse.status);
        const healthData = await healthResponse.text();
        console.log('Health check response:', healthData);
    } catch (error) {
        console.error('Health check failed:', error);
    }

    // 测试标签API
    try {
        const tagResponse = await fetch(`${baseURL}/tag`);
        console.log('Tag API response status:', tagResponse.status);
        const tagData = await tagResponse.text();
        console.log('Tag API response:', tagData);

        // 检查是否返回HTML
        if (tagData.includes('<!doctype html>')) {
            console.error('❌ Tag API returned HTML instead of JSON!');
            console.log('This indicates a routing issue on the server side.');
        } else {
            console.log('✅ Tag API returned proper response');
        }
    } catch (error) {
        console.error('Tag API test failed:', error);
    }
};

// 在开发环境中自动运行测试
if (process.env.NODE_ENV === 'development') {
    // 延迟执行，确保应用完全加载
    setTimeout(() => {
        testAPIConnectivity();
    }, 2000);
}