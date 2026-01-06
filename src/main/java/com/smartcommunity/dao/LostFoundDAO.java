package com.smartcommunity.dao;

import com.smartcommunity.model.LostFound;

import java.sql.SQLException;
import java.util.List;

/**
 * 失物招领DAO接口
 */
public interface LostFoundDAO extends BaseDAO<LostFound> {
    
    /**
     * 根据用户ID获取失物招领列表
     * @param userId 用户ID
     * @return 失物招领列表
     * @throws SQLException SQL异常
     */
    List<LostFound> getByUserId(Long userId) throws SQLException;
    
    /**
     * 根据状态获取失物招领列表
     * @param status 状态
     * @return 失物招领列表
     * @throws SQLException SQL异常
     */
    List<LostFound> getByStatus(int status) throws SQLException;
    
    /**
     * 搜索失物招领
     * @param keyword 搜索关键词
     * @return 失物招领列表
     * @throws SQLException SQL异常
     */
    List<LostFound> search(String keyword) throws SQLException;
    
    /**
     * 更新失物招领状态
     * @param id 失物招领ID
     * @param status 状态
     * @return 更新结果
     * @throws SQLException SQL异常
     */
    boolean updateStatus(Long id, int status) throws SQLException;
    
    /**
     * 更新失物招领认领信息
     * @param id 失物招领ID
     * @param claimerId 认领人ID
     * @return 更新结果
     * @throws SQLException SQL异常
     */
    boolean updateClaim(Long id, Long claimerId) throws SQLException;
}