package com.smartcommunity.listener;

import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

public class OnlineUserListener implements HttpSessionListener {
    // 使用AtomicInteger保证线程安全
    private static AtomicInteger onlineUserCount = new AtomicInteger(0);

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        // 会话创建时在线用户数+1
        int count = onlineUserCount.incrementAndGet();
        // 将在线用户数存储到ServletContext中，方便全局访问
        se.getSession().getServletContext().setAttribute("onlineUserCount", count);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        // 会话销毁时在线用户数-1
        int count = onlineUserCount.decrementAndGet();
        // 更新ServletContext中的在线用户数
        se.getSession().getServletContext().setAttribute("onlineUserCount", count);
    }

    // 获取在线用户数的静态方法
    public static int getOnlineUserCount() {
        return onlineUserCount.get();
    }
}