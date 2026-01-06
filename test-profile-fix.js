// 测试脚本：验证profile.html修复效果
const axios = require('axios');

// 服务器URL
const BASE_URL = 'http://localhost:8083/SmartCommunityServicePlatform';

// 测试用户凭证
const testUser = {
    username: 'service001',
    password: '123456'
};

async function runTest() {
    console.log('=== 开始测试profile.html修复效果 ===\n');
    
    try {
        // 步骤1：登录获取token
        console.log('步骤1：登录获取JWT令牌...');
        const loginResponse = await axios.post(`${BASE_URL}/api/users/login`, testUser);
        
        if (loginResponse.status !== 200 || loginResponse.data.code !== 200) {
            throw new Error('登录失败');
        }
        
        const token = loginResponse.data.data.token;
        console.log('✓ 登录成功，获取到令牌:', token.substring(0, 20) + '...');
        
        // 步骤2：使用token访问/api/users/me端点
        console.log('\n步骤2：使用令牌访问/api/users/me端点...');
        const userInfoResponse = await axios.get(`${BASE_URL}/api/users/me`, {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        
        console.log('✓ 请求成功，状态码:', userInfoResponse.status);
        console.log('响应数据结构:', JSON.stringify(userInfoResponse.data, null, 2));
        
        // 步骤3：验证嵌套数据结构解析
        console.log('\n步骤3：验证嵌套数据结构解析...');
        const response = userInfoResponse.data;
        
        // 模拟profile.html中的解析逻辑
        if (response.code === 200) {
            const userData = response.data;
            console.log('- 第一层解析 (response.data):', userData);
            
            // 处理可能的更深层次嵌套
            const user = userData.data ? (userData.data.data ? userData.data.data : userData.data) : userData;
            console.log('- 最终解析的user对象:', user);
            
            if (user && user.id) {
                console.log('✓ 用户信息解析成功！');
                console.log('  - 用户ID:', user.id);
                console.log('  - 用户名:', user.username);
                console.log('  - 手机号:', user.phone);
            } else {
                console.log('✗ 用户信息解析失败，用户对象不存在或格式不正确');
            }
        } else {
            console.log('✗ API返回错误状态码:', response.code);
        }
        
        console.log('\n=== 测试完成 ===');
        
    } catch (error) {
        console.error('✗ 测试过程中发生错误:', error.message);
        if (error.response) {
            console.error('  响应状态:', error.response.status);
            console.error('  响应数据:', error.response.data);
        }
    }
}

// 运行测试
runTest();
