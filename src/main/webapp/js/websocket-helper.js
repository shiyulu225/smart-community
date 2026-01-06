// WebSocket连接管理
var WebSocketHelper = (function() {
    var ws = null;
    var userId = null;
    var reconnectInterval = 5000; // 重连间隔5秒
    var maxReconnectAttempts = 5; // 最大重连尝试次数
    var reconnectAttempts = 0;
    var isConnecting = false;
    
    // 配置
    var config = {
        wsUrl: '/SmartCommunityServicePlatform/ws/messages/',
        onMessage: null,
        onConnect: null,
        onDisconnect: null
    };
    
    /**
     * 初始化WebSocket连接
     * @param {number} userId 用户ID
     * @param {Object} options 配置选项
     */
    function init(userIdValue, options) {
        userId = userIdValue;
        if (options) {
            Object.assign(config, options);
        }
        
        // 检查浏览器是否支持WebSocket
        if (!('WebSocket' in window) && !('MozWebSocket' in window)) {
            console.error('您的浏览器不支持WebSocket通信');
            return false;
        }
        
        connect();
        return true;
    }
    
    /**
     * 建立WebSocket连接
     */
    function connect() {
        if (isConnecting || (ws && ws.readyState === WebSocket.OPEN)) {
            return;
        }
        
        isConnecting = true;
        var wsUrl = config.wsUrl + userId;
        
        try {
            ws = new WebSocket(wsUrl);
            
            // 连接打开事件
            ws.onopen = function() {
                console.log('WebSocket连接已建立');
                isConnecting = false;
                reconnectAttempts = 0;
                if (config.onConnect) {
                    config.onConnect();
                }
            };
            
            // 接收消息事件
            ws.onmessage = function(event) {
                console.log('收到WebSocket消息:', event.data);
                var message = JSON.parse(event.data);
                
                // 处理紧急通知
                if (message.type === 5) { // TYPE_EMERGENCY
                    showEmergencyNotification(message);
                }
                
                // 调用自定义消息处理函数
                if (config.onMessage) {
                    config.onMessage(message);
                }
            };
            
            // 连接关闭事件
            ws.onclose = function(event) {
                console.log('WebSocket连接已关闭:', event.code, event.reason);
                ws = null;
                isConnecting = false;
                
                if (config.onDisconnect) {
                    config.onDisconnect();
                }
                
                // 尝试重连
                reconnect();
            };
            
            // 连接错误事件
            ws.onerror = function(error) {
                console.error('WebSocket连接错误:', error);
            };
            
        } catch (e) {
            console.error('建立WebSocket连接失败:', e);
            isConnecting = false;
            reconnect();
        }
    }
    
    /**
     * 尝试重连
     */
    function reconnect() {
        if (reconnectAttempts < maxReconnectAttempts) {
            reconnectAttempts++;
            console.log('正在尝试重新连接... (尝试 ' + reconnectAttempts + '/' + maxReconnectAttempts + ')');
            setTimeout(connect, reconnectInterval);
        } else {
            console.error('WebSocket重连失败，已达到最大尝试次数');
        }
    }
    
    /**
     * 显示紧急通知
     * @param {Object} message 消息对象
     */
    function showEmergencyNotification(message) {
        // 创建通知元素
        var notification = document.createElement('div');
        notification.className = 'emergency-notification';
        notification.innerHTML = `
            <div class="emergency-notification-header">
                <span class="emergency-icon">⚠️</span>
                <h4>紧急通知</h4>
                <button class="close-btn" onclick="this.parentElement.parentElement.remove()">×</button>
            </div>
            <div class="emergency-notification-content">
                <p>${message.content}</p>
                <small>${formatDate(message.createTime)}</small>
            </div>
        `;
        
        // 添加到页面
        document.body.appendChild(notification);
        
        // 添加CSS样式
        if (!document.getElementById('emergency-notification-style')) {
            var style = document.createElement('style');
            style.id = 'emergency-notification-style';
            style.textContent = `
                .emergency-notification {
                    position: fixed;
                    top: 20px;
                    right: 20px;
                    background-color: #dc3545;
                    color: white;
                    padding: 15px;
                    border-radius: 5px;
                    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
                    z-index: 9999;
                    max-width: 350px;
                    animation: slideIn 0.5s ease-out;
                }
                
                .emergency-notification-header {
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    margin-bottom: 10px;
                }
                
                .emergency-notification-header h4 {
                    margin: 0;
                    font-size: 16px;
                }
                
                .emergency-icon {
                    font-size: 20px;
                    margin-right: 10px;
                }
                
                .close-btn {
                    background: none;
                    border: none;
                    color: white;
                    font-size: 20px;
                    cursor: pointer;
                    padding: 0;
                    width: 24px;
                    height: 24px;
                    line-height: 24px;
                    text-align: center;
                }
                
                .emergency-notification-content {
                    font-size: 14px;
                }
                
                .emergency-notification-content p {
                    margin: 0 0 5px 0;
                }
                
                .emergency-notification-content small {
                    opacity: 0.8;
                }
                
                @keyframes slideIn {
                    from {
                        transform: translateX(100%);
                        opacity: 0;
                    }
                    to {
                        transform: translateX(0);
                        opacity: 1;
                    }
                }
            `;
            document.head.appendChild(style);
        }
        
        // 自动关闭通知（30秒后）
        setTimeout(function() {
            if (notification.parentNode) {
                notification.remove();
            }
        }, 30000);
    }
    
    /**
     * 断开WebSocket连接
     */
    function disconnect() {
        if (ws) {
            ws.close();
            ws = null;
        }
    }
    
    /**
     * 格式化日期
     * @param {string|number} dateTime 日期时间字符串或时间戳
     * @returns {string} 格式化后的日期字符串
     */
    function formatDate(dateTime) {
        var date = new Date(dateTime);
        return date.toLocaleString();
    }
    
    // 暴露公共方法
    return {
        init: init,
        disconnect: disconnect,
        connect: connect
    };
})();
