package com.smartcommunity.dao;

import com.smartcommunity.model.OperationLog;

import java.util.List;

/**
 * 操作日志DAO接口
 */
public interface OperationLogDAO extends BaseDAO<OperationLog> {
    /**
     * 根据用户ID查询操作日志
     *
     * @param userId 用户ID
     * @return 操作日志列表
     */
    List<OperationLog> getLogsByUserId(Long userId);

    /**
     * 根据操作类型查询操作日志
     *
     * @param operationType 操作类型
     * @return 操作日志列表
     */
    List<OperationLog> getLogsByOperationType(String operationType);

    /**
     * 根据状态查询操作日志
     *
     * @param status 操作状态
     * @return 操作日志列表
     */
    List<OperationLog> getLogsByStatus(Integer status);
}