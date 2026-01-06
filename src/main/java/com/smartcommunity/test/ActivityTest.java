package com.smartcommunity.test;

import com.smartcommunity.dao.ActivityDAO;
import com.smartcommunity.dao.impl.ActivityDAOImpl;
import com.smartcommunity.model.Activity;
import com.smartcommunity.utils.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 活动测试类
 */
public class ActivityTest {
    public static void main(String[] args) {
        // 创建ActivityDAO实例
        ActivityDAO activityDAO = new ActivityDAOImpl();
        Connection conn = null;
        
        try {
            // 获取数据库连接
            conn = DBUtil.getConnection();
            
            // 查询活动ID=2的记录
            Activity activity = activityDAO.selectById(conn, 2L);
            
            if (activity != null) {
                System.out.println("活动ID: " + activity.getId());
                System.out.println("活动标题: " + activity.getTitle());
                System.out.println("活动状态: " + activity.getStatus());
                System.out.println("当前参与人数: " + activity.getCurrentParticipants());
                System.out.println("最大参与人数: " + activity.getMaxParticipants());
                System.out.println("创建者类型: " + activity.getCreatorType());
                System.out.println("创建者ID: " + activity.getCreatorId());
                
                // 检查活动是否可以报名
                if (activity.getStatus() == Activity.STATUS_PUBLISHED) {
                    System.out.println("活动状态: 已发布");
                    if (activity.getCurrentParticipants() < activity.getMaxParticipants()) {
                        System.out.println("报名状态: 可以报名");
                    } else {
                        System.out.println("报名状态: 已报满");
                    }
                } else {
                    System.out.println("活动状态: 未发布或已结束");
                }
            } else {
                System.out.println("未找到活动ID=2的记录");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // 关闭数据库连接
            DBUtil.closeConnection(conn);
        }
    }
}