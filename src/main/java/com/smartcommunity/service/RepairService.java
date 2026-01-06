package com.smartcommunity.service;

import com.smartcommunity.model.Repair;

import java.sql.SQLException;
import java.util.List;

/**
 * 报修服务接口
 */
public interface RepairService {

    /**
     * 创建报修记录
     * @param repair 报修对象
     * @return 报修ID
     * @throws SQLException SQLException
     */
    Long createRepair(Repair repair) throws SQLException;

    /**
     * 根据ID获取报修记录
     * @param repairId 报修ID
     * @param userId 用户ID（确保只能查看自己的报修记录或管理员查看）
     * @return 报修对象
     * @throws SQLException SQLException
     */
    Repair getRepairById(Long repairId, Long userId) throws SQLException;

    /**
     * 根据用户ID获取报修记录列表
     * @param userId 用户ID
     * @param status 报修状态（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    List<Repair> getRepairsByUserId(Long userId, Integer status, Integer pageNum, Integer pageSize) throws SQLException;

    /**
     * 根据状态获取报修记录列表
     * @param status 报修状态
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    List<Repair> getRepairsByStatus(Integer status, Integer pageNum, Integer pageSize) throws SQLException;

    /**
     * 获取所有报修记录列表（管理员用）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    List<Repair> getAllRepairs(Integer pageNum, Integer pageSize, Integer status) throws SQLException;

    /**
     * 统计用户的报修记录数量
     * @param userId 用户ID
     * @param status 报修状态（可选）
     * @return 记录数量
     * @throws SQLException SQLException
     */
    long countRepairsByUserId(Long userId, Integer status) throws SQLException;

    /**
     * 统计指定状态的报修记录数量
     * @param status 报修状态
     * @return 记录数量
     * @throws SQLException SQLException
     */
    long countRepairsByStatus(Integer status) throws SQLException;

    /**
     * 统计所有报修记录数量
     * @return 记录数量
     * @throws SQLException SQLException
     */
    long countAllRepairs(Integer status) throws SQLException;

    /**
     * 指派维修人员
     * @param repairId 报修ID
     * @param assignedTo 维修人员ID
     * @param operatorId 操作人ID（管理员）
     * @return 是否成功
     * @throws SQLException SQLException
     */
    boolean assignRepairman(Long repairId, Long assignedTo, Long operatorId) throws SQLException;

    /**
     * 更新报修状态
     * @param repairId 报修ID
     * @param status 新状态
     * @param operatorId 操作人ID
     * @return 是否成功
     * @throws SQLException SQLException
     */
    boolean updateRepairStatus(Long repairId, Integer status, Long operatorId) throws SQLException;

    /**
     * 取消报修
     * @param repairId 报修ID
     * @param userId 用户ID（确保只能取消自己的报修）
     * @return 是否成功
     * @throws SQLException SQLException
     */
    boolean cancelRepair(Long repairId, Long userId) throws SQLException;

    /**
     * 更新报修记录
     * @param repair 报修对象
     * @param userId 用户ID（确保只能更新自己的报修）
     * @return 是否成功
     * @throws SQLException SQLException
     */
    boolean updateRepair(Repair repair, Long userId) throws SQLException;

    /**
     * 提交报修评价
     * @param repairId 报修ID
     * @param userId 用户ID（确保只能评价自己的报修）
     * @param evaluationContent 评价内容
     * @param evaluationScore 评价分数（0-5分）
     * @return 是否成功
     * @throws SQLException SQLException
     */
    boolean submitRepairEvaluation(Long repairId, Long userId, String evaluationContent, Integer evaluationScore) throws SQLException;

    /**
     * 根据指派的服务商ID获取报修记录列表
     * @param assignedTo 指派的服务商ID
     * @param status 报修状态（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    List<Repair> getRepairsByAssignedTo(Long assignedTo, Integer status, Integer pageNum, Integer pageSize) throws SQLException;

    /**
     * 统计指派给指定服务商的报修记录数量
     * @param assignedTo 指派的服务商ID
     * @param status 报修状态（可选）
     * @return 记录数量
     * @throws SQLException SQLException
     */
    long countRepairsByAssignedTo(Long assignedTo, Integer status) throws SQLException;
}