package com.smartcommunity.dao;

import com.smartcommunity.model.SkillExchange;

import java.sql.SQLException;
import java.util.List;

/**
 * 技能交换DAO接口
 */
public interface SkillExchangeDAO extends BaseDAO<SkillExchange> {
    
    /**
     * 根据用户ID获取技能交换列表
     * @param userId 用户ID
     * @return 技能交换列表
     * @throws SQLException SQL异常
     */
    List<SkillExchange> getByUserId(Long userId) throws SQLException;
    
    /**
     * 根据技能类型获取技能交换列表
     * @param skillType 技能类型
     * @return 技能交换列表
     * @throws SQLException SQL异常
     */
    List<SkillExchange> getBySkillType(String skillType) throws SQLException;
    
    /**
     * 根据状态获取技能交换列表
     * @param status 状态
     * @return 技能交换列表
     * @throws SQLException SQL异常
     */
    List<SkillExchange> getByStatus(int status) throws SQLException;
    
    /**
     * 搜索技能交换
     * @param keyword 搜索关键词
     * @return 技能交换列表
     * @throws SQLException SQL异常
     */
    List<SkillExchange> search(String keyword) throws SQLException;
    
    /**
     * 更新技能交换状态
     * @param id 技能交换ID
     * @param status 状态
     * @return 更新结果
     * @throws SQLException SQL异常
     */
    boolean updateStatus(Long id, int status) throws SQLException;
    
    /**
     * 更新技能交换完成信息
     * @param id 技能交换ID
     * @param exchangedWith 交换对象ID
     * @param completionTime 完成时间
     * @return 更新结果
     * @throws SQLException SQL异常
     */
    boolean updateCompletion(Long id, Long exchangedWith, java.util.Date completionTime) throws SQLException;
}