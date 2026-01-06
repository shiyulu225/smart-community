package com.smartcommunity.service;

import com.smartcommunity.model.LostFound;

import java.sql.SQLException;
import java.util.List;

/**
 * 失物招领服务接口
 */
public interface LostFoundService {

    /**
     * 发布失物招领
     * @param lostFound 失物招领对象
     * @return 失物招领ID
     * @throws SQLException SQLException
     */
    Long publishLostFound(LostFound lostFound) throws SQLException;

    /**
     * 更新失物招领信息
     * @param lostFound 失物招领对象
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateLostFound(LostFound lostFound) throws SQLException;

    /**
     * 删除失物招领
     * @param id 失物招领ID
     * @param userId 用户ID
     * @return 是否删除成功
     * @throws SQLException SQLException
     */
    boolean deleteLostFound(Long id, Long userId) throws SQLException;

    /**
     * 根据ID获取失物招领详情
     * @param id 失物招领ID
     * @return 失物招领对象
     * @throws SQLException SQLException
     */
    LostFound getLostFoundById(Long id) throws SQLException;

    /**
     * 根据用户ID获取失物招领列表
     * @param userId 用户ID
     * @return 失物招领列表
     * @throws SQLException SQLException
     */
    List<LostFound> getLostFoundsByUserId(Long userId) throws SQLException;

    /**
     * 根据状态获取失物招领列表
     * @param status 状态
     * @return 失物招领列表
     * @throws SQLException SQLException
     */
    List<LostFound> getLostFoundsByStatus(int status) throws SQLException;

    /**
     * 搜索失物招领
     * @param keyword 搜索关键词
     * @return 失物招领列表
     * @throws SQLException SQLException
     */
    List<LostFound> searchLostFounds(String keyword) throws SQLException;

    /**
     * 更新失物招领状态
     * @param id 失物招领ID
     * @param userId 用户ID
     * @param status 新状态
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateStatus(Long id, Long userId, int status) throws SQLException;

    /**
     * 认领失物
     * @param id 失物招领ID
     * @param userId 认领人ID
     * @return 是否认领成功
     * @throws SQLException SQLException
     */
    boolean claimLostItem(Long id, Long userId) throws SQLException;

    /**
     * 获取所有失物招领列表
     * @return 失物招领列表
     * @throws SQLException SQLException
     */
    List<LostFound> getAllLostFounds() throws SQLException;
}