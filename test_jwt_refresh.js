const axios = require('axios');

// 配置
const BASE_URL = 'http://localhost:8083/SmartCommunityServicePlatform';
const TEST_USER = {
    username: 'resident001',
    password: '123456'
};

async function testJWTWorkflow() {
    try {
        console.log('=== JWT令牌刷新测试 ===\n');
        
        // 1. 登录获取初始令牌
        console.log('1. 执行登录获取初始令牌...');
        const loginResponse = await axios.post(`${BASE_URL}/api/user/login`, TEST_USER);
        
        if (loginResponse.data.code !== 200) {
            throw new Error(`登录失败: ${loginResponse.data.message}`);
        }
        
        const initialToken = loginResponse.data.data.token;
        const userInfo = loginResponse.data.data.user;
        
        console.log('✅ 登录成功!');
        console.log('初始令牌:', initialToken);
        console.log('用户信息:', JSON.stringify(userInfo, null, 2));
        console.log();
        
        // 2. 使用令牌访问受保护资源
        console.log('2. 使用令牌访问受保护资源...');
        const protectedResponse = await axios.get(`${BASE_URL}/api/user/me`, {
            headers: {
                'Authorization': `Bearer ${initialToken}`
            }
        });
        
        if (protectedResponse.data.code !== 200) {
            throw new Error(`访问受保护资源失败: ${protectedResponse.data.message}`);
        }
        
        console.log('✅ 访问受保护资源成功!');
        console.log('用户信息:', JSON.stringify(protectedResponse.data.data, null, 2));
        console.log();
        
        // 3. 刷新令牌
        console.log('3. 刷新令牌...');
        const refreshResponse = await axios.post(`${BASE_URL}/api/users/refreshToken`, {
            token: initialToken
        });
        
        if (refreshResponse.data.code !== 200) {
            throw new Error(`刷新令牌失败: ${refreshResponse.data.message}`);
        }
        
        const refreshedToken = refreshResponse.data.data.token;
        console.log('✅ 令牌刷新成功!');
        console.log('新令牌:', refreshedToken);
        console.log();
        
        // 4. 使用刷新后的令牌访问受保护资源
        console.log('4. 使用刷新后的令牌访问受保护资源...');
        const refreshedProtectedResponse = await axios.get(`${BASE_URL}/api/user/me`, {
            headers: {
                'Authorization': `Bearer ${refreshedToken}`
            }
        });
        
        if (refreshedProtectedResponse.data.code !== 200) {
            throw new Error(`使用刷新后的令牌访问受保护资源失败: ${refreshedProtectedResponse.data.message}`);
        }
        
        console.log('✅ 使用刷新后的令牌访问受保护资源成功!');
        console.log('用户信息:', JSON.stringify(refreshedProtectedResponse.data.data, null, 2));
        console.log();
        
        console.log('=== 所有测试通过! JWT令牌刷新功能正常工作 ===');
        
    } catch (error) {
        console.error('❌ 测试失败:', error.message);
        if (error.response) {
            console.error('响应状态:', error.response.status);
            console.error('响应数据:', JSON.stringify(error.response.data, null, 2));
        }
    }
}

// 运行测试
testJWTWorkflow();
