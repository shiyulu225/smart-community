// API Helper 用于全局AJAX配置和错误处理
var ApiHelper = (function() {
    
    // API基础URL
    var baseUrl = '/SmartCommunityServicePlatform/api';
    
    /**
     * 初始化API助手，设置全局AJAX配置
     */
    function init() {
        // 设置全局AJAX默认配置
        $.ajaxSetup({
            headers: {
                'X-Requested-With': 'XMLHttpRequest'
            },
            error: function(xhr, status, error) {
                handleAjaxError(xhr, status, error);
            }
        });
    }
    
    /**
     * 获取JWT令牌
     * @returns {string|null} JWT令牌
     */
    function getToken() {
        return localStorage.getItem('token');
    }
    
    /**
     * 解析JWT令牌
     * @param {string} token JWT令牌
     * @returns {Object|null} 解析后的令牌对象
     */
    function parseToken(token) {
        if (!token) {
            return null;
        }
        
        try {
            // JWT令牌格式：header.payload.signature
            var parts = token.split('.');
            if (parts.length !== 3) {
                return null;
            }
            
            // 解码payload部分
            var payload = parts[1];
            // 处理Base64编码（JWT使用的是URL安全的Base64编码）
            payload = payload.replace(/-/g, '+').replace(/_/g, '/');
            while (payload.length % 4) {
                payload += '=';
            }
            
            // 解码并解析JSON
            var decoded = decodeURIComponent(escape(window.atob(payload)));
            return JSON.parse(decoded);
        } catch (e) {
            console.error('解析JWT令牌失败:', e);
            return null;
        }
    }
    
    /**
     * 检查JWT令牌是否过期
     * @param {string} token JWT令牌
     * @returns {boolean} 是否过期
     */
    function isTokenExpired(token) {
        var payload = parseToken(token);
        if (!payload || !payload.exp) {
            return true; // 无法解析或没有过期时间，视为过期
        }
        
        // 转换为毫秒时间戳并比较
        var now = Date.now() / 1000; // 当前时间（秒）
        return payload.exp < now;
    }
    
    /**
     * 检查JWT令牌是否即将过期（在指定时间内过期）
     * @param {string} token JWT令牌
     * @param {number} minutesBefore 过期前多少分钟视为即将过期
     * @returns {boolean} 是否即将过期
     */
    function isTokenExpiringSoon(token, minutesBefore) {
        var payload = parseToken(token);
        if (!payload || !payload.exp) {
            return true; // 无法解析或没有过期时间，视为即将过期
        }
        
        var now = Date.now() / 1000; // 当前时间（秒）
        var expiringTime = payload.exp - (minutesBefore || 30) * 60; // 过期前30分钟
        return now > expiringTime;
    }
    
    /**
     * 刷新JWT令牌
     * @returns {Promise} 刷新令牌的Promise
     */
    function refreshToken() {
        var token = getToken();
        if (!token) {
            return Promise.reject(new Error('没有令牌可以刷新'));
        }
        
        return $.ajax({
            url: getUrl('/user/refreshToken'),
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ token: token })
        }).then(function(response) {
            if (response && response.code === 200 && response.data && response.data.token) {
                // 保存新令牌
                setToken(response.data.token);
                console.log('JWT令牌刷新成功');
                return response.data.token;
            } else {
                throw new Error('刷新令牌失败: ' + (response ? response.message : '未知错误'));
            }
        }).catch(function(error) {
            console.error('刷新令牌失败:', error);
            // 刷新失败，移除认证信息并跳转到登录页面
            removeAuthInfo();
            alert('登录已过期，请重新登录');
            window.location.href = '/SmartCommunityServicePlatform/login.html';
            throw error;
        });
    }
    
    /**
     * 检查本地存储的令牌是否过期
     * @returns {boolean} 是否过期
     */
    function checkTokenExpiration() {
        var token = getToken();
        if (!token) {
            return false; // 没有令牌，不需要处理
        }
        
        if (isTokenExpired(token)) {
            console.error('JWT令牌已过期');
            
            // 移除本地存储的认证信息
            removeAuthInfo();
            
            // 显示登录过期提示
            alert('登录已过期，请重新登录');
            
            // 跳转到登录页面
            window.location.href = '/SmartCommunityServicePlatform/login.html';
            return true;
        }
        
        return false;
    }
    
    /**
     * 设置JWT令牌到localStorage
     * @param {string} token JWT令牌
     */
    function setToken(token) {
        localStorage.setItem('token', token);
    }
    
    /**
     * 移除JWT令牌和用户信息
     */
    function removeAuthInfo() {
        localStorage.removeItem('token');
        localStorage.removeItem('userInfo');
    }
    
    /**
     * 获取用户信息
     * @returns {Object|null} 用户信息对象
     */
    function getUserInfo() {
        var userInfo = localStorage.getItem('userInfo');
        return userInfo ? JSON.parse(userInfo) : null;
    }
    
    /**
     * 设置用户信息到localStorage
     * @param {Object} userInfo 用户信息对象
     */
    function setUserInfo(userInfo) {
        localStorage.setItem('userInfo', JSON.stringify(userInfo));
    }
    
    /**
     * 处理AJAX错误
     * @param {Object} xhr XMLHttpRequest对象
     * @param {string} status 错误状态
     * @param {string} error 错误信息
     */
    function handleAjaxError(xhr, status, error) {
        console.error('AJAX请求错误:', error);
        console.error('状态码:', xhr.status);
        console.error('响应内容:', xhr.responseText);
        
        try {
            var response = JSON.parse(xhr.responseText);
            
            // 处理401未授权错误（登录过期或无效令牌）
            if (xhr.status === 401) {
                console.error('登录已过期或令牌无效，尝试自动刷新令牌...');
                
                // 尝试刷新令牌
                refreshToken().then(function(newToken) {
                    // 刷新成功，重新发送原始请求
                    // 由于我们无法直接获取原始请求选项，这里只能提示用户重试
                    alert('登录已自动刷新，请重试操作');
                    // 刷新页面以确保所有组件使用新令牌
                    window.location.reload();
                }).catch(function(refreshError) {
                    console.error('刷新令牌失败，需要重新登录');
                    // 刷新失败，移除认证信息并跳转到登录页面
                    removeAuthInfo();
                    alert('登录已过期，请重新登录');
                    window.location.href = '/SmartCommunityServicePlatform/login.html';
                });
                return;
            }
            
            // 处理403禁止访问错误
            if (xhr.status === 403) {
                alert('您没有权限执行此操作');
                return;
            }
            
            // 处理其他业务错误
            if (response && response.message) {
                alert(response.message);
            }
        } catch (e) {
            // 解析JSON失败，显示通用错误
            alert('网络请求失败，请稍后重试');
        }
    }
    
    /**
     * 发送带有认证信息的AJAX请求
     * @param {Object} options AJAX请求选项
     * @returns {Promise} AJAX请求的Promise对象
     */
    function ajax(options) {
        // 请求发送前检查令牌是否过期
        if (checkTokenExpiration()) {
            // 如果令牌已过期，会自动跳转到登录页面，此处返回一个被拒绝的Promise
            return $.Deferred().reject({ status: 401, message: '登录已过期' }).promise();
        }
        
        var token = getToken();
        
        // 如果有令牌，检查是否即将过期
        if (token && isTokenExpiringSoon(token, 30)) {
            console.log('JWT令牌即将过期，尝试自动刷新...');
            // 刷新令牌后再发送请求
            return refreshToken().then(function(newToken) {
                // 重新发送原始请求
                return sendRequestWithToken(options, newToken);
            });
        }
        
        // 正常发送请求
        return sendRequestWithToken(options, token);
    }
    
    /**
     * 使用指定令牌发送AJAX请求
     * @param {Object} options AJAX请求选项
     * @param {string} token JWT令牌
     * @returns {Promise} AJAX请求的Promise对象
     */
    function sendRequestWithToken(options, token) {
        // 创建请求选项的副本，避免修改原始对象
        var requestOptions = $.extend({}, options);
        
        // 添加详细调试日志
        console.log('=== API请求详细信息 ===');
        console.log('请求URL:', requestOptions.url);
        console.log('请求类型:', requestOptions.type);
        console.log('原始token:', token ? token.substring(0, 20) + '...' : '无');
        
        // 从localStorage再次获取token进行验证
        var localStorageToken = localStorage.getItem('token');
        console.log('localStorage中的token:', localStorageToken ? localStorageToken.substring(0, 20) + '...' : '无');
        
        // 如果有令牌，添加到请求头
        if (token) {
            requestOptions.headers = requestOptions.headers || {};
            requestOptions.headers['Authorization'] = 'Bearer ' + token;
            console.log('Authorization请求头:', requestOptions.headers['Authorization']);
        } else {
            console.warn('没有提供token，请求将不包含Authorization头');
        }
        
        // 如果是POST/PUT请求，默认设置Content-Type为application/json
        if (['POST', 'PUT', 'PATCH'].indexOf(requestOptions.type.toUpperCase()) !== -1) {
            requestOptions.contentType = requestOptions.contentType || 'application/json';
        }
        
        console.log('最终请求选项:', requestOptions);
        console.log('=== API请求详细信息结束 ===');
        
        return $.ajax(requestOptions);
    }
    
    /**
     * 检查用户是否已登录
     * @returns {boolean} 是否已登录
     */
    function isLoggedIn() {
        return !!getToken();
    }
    
    /**
     * 检查登录状态，如果未登录则跳转到登录页面
     * @returns {boolean} 是否已登录
     */
    function checkLogin() {
        if (!isLoggedIn()) {
            alert('请先登录');
            // 添加延迟，确保资源加载完成后再跳转
            setTimeout(function() {
                window.location.href = '/SmartCommunityServicePlatform/login.html';
            }, 100);
            return false;
        }
        return true;
    }
    
    /**
     * 清理和验证URL
     * @param {string} url 需要清理的URL
     * @returns {string} 清理后的有效URL
     */
    function cleanUrl(url) {
        if (!url) {
            return '';
        }
        
        // 移除URL前后的空格和特殊字符
        url = url.trim();
        
        // 特殊处理：如果URL包含localhost或127.0.0.1
        if (url.includes('localhost') || url.includes('127.0.0.1')) {
            // 直接提取有效的主机名和路径部分
            var localhostMatch = url.match(/(localhost|127\.0\.0\.1)(:\d+)?\/?(.*)/i);
            if (localhostMatch) {
                // 重建正确的URL基础
                url = 'http://' + localhostMatch[0];
            }
        } else {
            // 处理包含多个http://的畸形URL
            // 查找localhost或127.0.0.1的位置
            var hostIndex = url.indexOf('localhost');
            if (hostIndex === -1) {
                hostIndex = url.indexOf('127.0.0.1');
            }
            
            if (hostIndex !== -1) {
                // 提取从localhost或127.0.0.1开始的部分
                url = 'http://' + url.substring(hostIndex);
            }
        }
        
        // 确保协议部分格式正确
        url = url.replace(/http(s?)\/\//i, 'http$1://');
        
        // 移除URL中可能存在的%20（空格）
        url = url.replace(/%20/g, '');
        
        // 移除URL末尾的特殊字符
        url = url.replace(/[\s\-]+$/, '');
        
        // 移除URL中的其他异常字符
        url = url.replace(/[^a-zA-Z0-9:\/._-]/g, '');
        
        return url;
    }

    /**
     * 获取API完整URL
     * @param {string} endpoint API端点
     * @returns {string} 完整的API URL
     */
    function getUrl(endpoint) {
        // 如果endpoint已经是完整URL，则清理后返回
        if (endpoint.startsWith('http://') || endpoint.startsWith('https://')) {
            return cleanUrl(endpoint);
        }
        
        // 确保endpoint以/开头
        if (!endpoint.startsWith('/')) {
            endpoint = '/' + endpoint;
        }
        
        return baseUrl + endpoint;
    }
    
    // 暴露公共方法
    return {
        init: init,
        getToken: getToken,
        setToken: setToken,
        removeAuthInfo: removeAuthInfo,
        getUserInfo: getUserInfo,
        setUserInfo: setUserInfo,
        ajax: ajax,
        isLoggedIn: isLoggedIn,
        checkLogin: checkLogin,
        getUrl: getUrl,
        cleanUrl: cleanUrl,
        checkTokenExpiration: checkTokenExpiration
    };
})();

// 页面加载完成后初始化API助手
document.addEventListener('DOMContentLoaded', function() {
    ApiHelper.init();
});