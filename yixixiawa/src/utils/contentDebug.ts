// 调试Content API的工具函数
export const debugContentAPI = () => {
    console.log('=== Content API 调试信息 ===');

    // 检查认证token
    const token = localStorage.getItem('auth_token');
    console.log('1. 认证Token状态:');
    console.log('   - Token存在:', !!token);
    console.log('   - Token长度:', token ? token.length : 0);
    console.log('   - Token前20字符:', token ? token.substring(0, 20) + '...' : '无');

    // 检查环境配置
    console.log('2. 环境配置:');
    console.log('   - NODE_ENV:', process.env.NODE_ENV);
    console.log('   - 基础URL:', process.env.NODE_ENV === 'production' ? 'http://yixixiawa.top' : 'http://127.0.0.1:18800');

    // 返回调试信息对象
    return {
        hasToken: !!token,
        tokenLength: token ? token.length : 0,
        environment: process.env.NODE_ENV,
        baseURL: process.env.NODE_ENV === 'production' ? 'http://yixixiawa.top' : 'http://127.0.0.1:18800'
    };
};

// 测试Content API连通性
export const testContentAPI = async () => {
    const debugInfo = debugContentAPI();
    console.log('开始测试Content API连通性...');

    try {
        // 测试GET请求（不需要认证）
        const baseURL = debugInfo.baseURL;
        const getResponse = await fetch(`${baseURL}/content`);
        console.log('GET /content 响应状态:', getResponse.status);
        const getData = await getResponse.text();
        console.log('GET响应数据:', getData.substring(0, 200));

        if (debugInfo.hasToken) {
            // 测试POST请求（需要认证）
            const testContent = {
                title: "测试文章",
                content: "这是一个测试文章内容",
                briefIntroduction: "测试摘要"
            };

            const postResponse = await fetch(`${baseURL}/content`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${localStorage.getItem('auth_token')}`
                },
                body: JSON.stringify(testContent)
            });

            console.log('POST /content 响应状态:', postResponse.status);
            const postData = await postResponse.text();
            console.log('POST响应数据:', postData.substring(0, 200));

            if (postResponse.status === 500) {
                console.error('❌ 500错误详情:', postData);
            }
        } else {
            console.warn('⚠️ 没有认证token，跳过POST测试');
        }

    } catch (error) {
        console.error('API测试失败:', error);
    }
};

// 在控制台暴露调试函数
if (typeof window !== 'undefined') {
    (window as any).debugContentAPI = debugContentAPI;
    (window as any).testContentAPI = testContentAPI;
}