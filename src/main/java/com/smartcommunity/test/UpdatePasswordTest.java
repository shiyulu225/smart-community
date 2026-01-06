package com.smartcommunity.test;

import com.smartcommunity.dao.UserDAO;
import com.smartcommunity.dao.impl.UserDAOImpl;
import com.smartcommunity.service.UserService;
import com.smartcommunity.service.impl.UserServiceImpl;
import com.smartcommunity.utils.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 测试更新用户密码
 */
public class UpdatePasswordTest {
    public static void main(String[] args) {
        try {
            // 初始化服务
            UserService userService = new UserServiceImpl();
            UserDAO userDAO = new UserDAOImpl();
            
            String username = "testuser3";
            String newPassword = "password123";
            
            System.out.println("准备更新用户 '" + username + "' 的密码为 '" + newPassword + "'");
            
            // 获取数据库连接
            Connection conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 查询用户信息
            com.smartcommunity.model.User user = userDAO.selectByUsername(conn, username);
            if (user == null) {
                System.out.println("用户不存在");
                return;
            }
            
            System.out.println("找到用户: ID=" + user.getId() + ", 用户名=" + user.getUsername());
            
            // 更新密码（使用UserServiceImpl的方法）
            boolean success = userService.resetPassword(user.getId(), newPassword);
            
            if (success) {
                System.out.println("密码更新成功！");
                
                // 验证更新后的密码
                conn = DBUtil.getConnection();
                com.smartcommunity.model.User updatedUser = userDAO.selectByUsername(conn, username);
                System.out.println("新的密码哈希: " + updatedUser.getPassword());
                System.out.println("新的Salt值: " + updatedUser.getSalt());
                
                // 使用login方法验证密码
                try {
                    com.smartcommunity.model.User loggedInUser = userService.login(username, newPassword, "127.0.0.1");
                    System.out.println("密码验证成功！可以登录。");
                } catch (SQLException e) {
                    System.out.println("密码验证失败: " + e.getMessage());
                }
            } else {
                System.out.println("密码更新失败！");
            }
            
            DBUtil.closeConnection(conn);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}