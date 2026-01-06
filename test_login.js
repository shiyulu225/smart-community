// 测试登录API的简单脚本
const http = require('http');

const postData = JSON.stringify({
    username: 'admin',
    password: 'admin123'
});

const options = {
    hostname: 'localhost',
    port: 8083,
    path: '/SmartCommunityServicePlatform/api/users/login',
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'Content-Length': postData.length
    }
};

const req = http.request(options, (res) => {
    console.log(`状态码: ${res.statusCode}`);
    console.log(`响应头: ${JSON.stringify(res.headers)}`);
    
    let data = '';
    res.on('data', (chunk) => {
        data += chunk;
    });
    
    res.on('end', () => {
        console.log('响应体:', data);
    });
});

req.on('error', (e) => {
    console.error(`请求失败: ${e.message}`);
});

// 发送请求体
req.write(postData);
req.end();
