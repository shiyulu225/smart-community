package com.smartcommunity.service;

import com.smartcommunity.model.Like;
import java.sql.SQLException;

/**
 * 点赞服务接口
 */
public interface LikeService {
    /**
     * 点赞动态
     * @param userId 用户ID
     * @param momentId 动态ID
     * @return 点赞结果
     * @throws SQLException SQLException
     */
    boolean likeMoment(Long userId, Long momentId) throws SQLException;
    
    /**
     * 取消点赞
     * @param userId 用户ID
     * @param momentId 动态ID
     * @return 取消点赞结果
     * @throws SQLException SQLException
     */
    boolean unlikeMoment(Long userId, Long momentId) throws SQLException;
    
    /**
     * 检查用户是否已点赞
     * @param userId 用户ID
     * @param momentId 动态ID
     * @return 是否已点赞
     */
    boolean isLiked(Long userId, Long momentId);
    
    /**
     * 获取动态的点赞数
     * @param momentId 动态ID
     * @return 点赞数
     */
    long getLikeCount(Long momentId);
}