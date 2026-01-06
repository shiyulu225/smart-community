package com.smartcommunity.test;

import com.smartcommunity.dao.impl.MomentDAOImpl;
import com.smartcommunity.model.Moment;
import com.smartcommunity.utils.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;

public class MomentInsertTest {
    public static void main(String[] args) {
        Connection conn = null;
        try {
            // 获取数据库连接
            conn = DBUtil.getConnection();
            System.out.println("成功获取数据库连接");
            
            // 创建Moment对象
            Moment moment = new Moment();
            moment.setUserId(1L); // 使用已存在的用户ID
            moment.setContent("测试动态内容");
            moment.setImages(null);
            moment.setLikeCount(0);
            moment.setCommentCount(0);
            moment.setCreateTime(new Date());
            moment.setUpdateTime(new Date());
            moment.setDeleted(0);
            moment.setVersion(1);
            
            // 测试插入操作
            MomentDAOImpl momentDAO = new MomentDAOImpl();
            System.out.println("开始执行插入操作...");
            int result = momentDAO.insert(conn, moment);
            System.out.println("插入结果: " + result);
            System.out.println("插入成功，动态ID: " + moment.getId());
            
        } catch (SQLException e) {
            System.out.println("SQL异常: " + e.getMessage());
            System.out.println("SQL状态: " + e.getSQLState());
            System.out.println("错误代码: " + e.getErrorCode());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("异常: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                    System.out.println("数据库连接已关闭");
                } catch (SQLException e) {
                    System.out.println("关闭连接失败: " + e.getMessage());
                }
            }
        }
    }
}
