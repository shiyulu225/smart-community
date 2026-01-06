package com.smartcommunity.service;

import com.smartcommunity.model.Moment;
import java.util.List;
import java.sql.SQLException;

/**
 * 邻里圈动态服务接口
 */
public interface MomentService {
    /**
     * 创建动态
     * @param moment 动态对象
     * @return 创建结果
     * @throws SQLException SQLException
     */
    boolean createMoment(Moment moment) throws SQLException;
    
    /**
     * 删除动态
     * @param id 动态ID
     * @return 删除结果
     * @throws SQLException SQLException
     */
    boolean deleteMoment(Long id) throws SQLException;
    
    /**
     * 根据ID获取动态
     * @param id 动态ID
     * @return 动态对象
     * @throws SQLException SQLException
     */
    Moment getMomentById(Long id) throws SQLException;
    
    /**
     * 分页获取动态列表
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 动态列表
     */
    List<Moment> getMomentList(int start, int pageSize);
    
    /**
     * 根据用户ID分页获取动态列表
     * @param userId 用户ID
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 动态列表
     */
    List<Moment> getMomentListByUserId(Long userId, int start, int pageSize);
}