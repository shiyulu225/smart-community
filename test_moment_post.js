// 简单的动态发布测试脚本
const http = require('http');

// 请求参数
const postData = JSON.stringify({
  content: '测试动态内容'
});

// 请求选项
const options = {
  hostname: 'localhost',
  port: 8081,
  path: '/SmartCommunityServicePlatform/api/moments',
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Content-Length': Buffer.byteLength(postData)
  }
};

// 发送请求
const req = http.request(options, (res) => {
  console.log(`状态码: ${res.statusCode}`);
  console.log(`响应头: ${JSON.stringify(res.headers)}`);
  res.setEncoding('utf8');
  res.on('data', (chunk) => {
    console.log(`响应体: ${chunk}`);
  });
  res.on('end', () => {
    console.log('响应结束');
  });
});

// 处理错误
req.on('error', (e) => {
  console.error(`请求错误: ${e.message}`);
});

// 发送数据
req.write(postData);
req.end();
