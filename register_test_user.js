// 创建测试用户的脚本
const http = require('http');

// 生成唯一用户名
const timestamp = Date.now();
const uniqueUsername = `testuser_${timestamp}`;
const uniqueEmail = `testuser_${timestamp}@example.com`;
const uniquePhone = `13800${timestamp % 1000000}`;

// 注册数据
const registerData = JSON.stringify({
    username: uniqueUsername,
    password: 'password123456',
    phone: uniquePhone,
    email: uniqueEmail,
    role: 0, // 普通用户角色
    buildingNo: '1',
    unitNo: '1',
    roomNo: '102'
});

// 请求选项
const options = {
    hostname: 'localhost',
    port: 8083,
    path: '/SmartCommunityServicePlatform/api/users/register',
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'Content-Length': Buffer.byteLength(registerData)
    }
};

// 发送请求
const req = http.request(options, (res) => {
    let data = '';
    res.setEncoding('utf8');
    res.on('data', (chunk) => {
        data += chunk;
    });
    res.on('end', () => {
        console.log(`注册请求状态码: ${res.statusCode}`);
        console.log(`注册响应: ${data}`);
        if (res.statusCode === 200) {
            console.log('✅ 测试用户创建成功！');
            console.log('用户名:', uniqueUsername);
            console.log('密码: password123456');
            console.log('手机号:', uniquePhone);
            console.log('邮箱:', uniqueEmail);
        } else {
            console.log('❌ 测试用户创建失败');
        }
    });
});

// 处理错误
req.on('error', (e) => {
    console.error(`注册请求错误: ${e.message}`);
});

// 发送数据
req.write(registerData);
req.end();
