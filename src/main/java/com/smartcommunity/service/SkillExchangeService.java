package com.smartcommunity.service;

import com.smartcommunity.model.SkillExchange;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 技能交换服务接口
 */
public interface SkillExchangeService {

    /**
     * 发布技能交换
     * @param skillExchange 技能交换对象
     * @return 技能交换ID
     * @throws SQLException SQLException
     */
    Long publishSkillExchange(SkillExchange skillExchange) throws SQLException;

    /**
     * 更新技能交换信息
     * @param skillExchange 技能交换对象
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateSkillExchange(SkillExchange skillExchange) throws SQLException;

    /**
     * 删除技能交换
     * @param id 技能交换ID
     * @param userId 用户ID
     * @return 是否删除成功
     * @throws SQLException SQLException
     */
    boolean deleteSkillExchange(Long id, Long userId) throws SQLException;

    /**
     * 根据ID获取技能交换详情
     * @param id 技能交换ID
     * @return 技能交换对象
     * @throws SQLException SQLException
     */
    SkillExchange getSkillExchangeById(Long id) throws SQLException;

    /**
     * 根据用户ID获取技能交换列表
     * @param userId 用户ID
     * @return 技能交换列表
     * @throws SQLException SQLException
     */
    List<SkillExchange> getSkillExchangesByUserId(Long userId) throws SQLException;

    /**
     * 根据技能类型获取技能交换列表
     * @param skillType 技能类型
     * @return 技能交换列表
     * @throws SQLException SQLException
     */
    List<SkillExchange> getSkillExchangesByType(String skillType) throws SQLException;

    /**
     * 搜索技能交换
     * @param keyword 搜索关键词
     * @return 技能交换列表
     * @throws SQLException SQLException
     */
    List<SkillExchange> searchSkillExchanges(String keyword) throws SQLException;

    /**
     * 更新技能交换状态
     * @param id 技能交换ID
     * @param userId 用户ID
     * @param status 新状态
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateStatus(Long id, Long userId, int status) throws SQLException;

    /**
     * 完成技能交换
     * @param id 技能交换ID
     * @param userId 用户ID
     * @param exchangedWith 交换对象ID
     * @param completionTime 完成时间
     * @return 是否完成成功
     * @throws SQLException SQLException
     */
    boolean completeExchange(Long id, Long userId, Long exchangedWith, Date completionTime) throws SQLException;
}