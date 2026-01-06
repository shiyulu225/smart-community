package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.OperationLogDAO;
import com.smartcommunity.model.OperationLog;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 操作日志DAO实现类
 */
public class OperationLogDAOImpl extends BaseDAOImpl<OperationLog> implements OperationLogDAO {
    private static final Logger logger = LogManager.getLogger(OperationLogDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `operation_log` (user_id, user_name, operation_type, operation_content, request_url, request_method, request_params, client_ip, status, error_message, create_time, update_time, creator_id, updater_id, deleted, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String DELETE_SQL = "DELETE FROM `operation_log` WHERE id = ?";
    private static final String UPDATE_SQL = "UPDATE `operation_log` SET user_id = ?, user_name = ?, operation_type = ?, operation_content = ?, request_url = ?, request_method = ?, request_params = ?, client_ip = ?, status = ?, error_message = ?, update_time = ?, updater_id = ?, version = version + 1 WHERE id = ? AND version = ?";
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `operation_log` WHERE id = ? AND deleted = 0";
    private static final String SELECT_ALL_SQL = "SELECT * FROM `operation_log` WHERE deleted = 0 ORDER BY create_time DESC";
    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM `operation_log` WHERE user_id = ? AND deleted = 0 ORDER BY create_time DESC";
    private static final String SELECT_BY_OPERATION_TYPE_SQL = "SELECT * FROM `operation_log` WHERE operation_type = ? AND deleted = 0 ORDER BY create_time DESC";
    private static final String SELECT_BY_STATUS_SQL = "SELECT * FROM `operation_log` WHERE status = ? AND deleted = 0 ORDER BY create_time DESC";

    @Override
    public int insert(Connection conn, OperationLog operationLog) throws SQLException {
        setBaseEntityProperties(operationLog, true);
        return update(conn, INSERT_SQL, operationLog.getUserId(), operationLog.getUserName(), operationLog.getOperationType(), operationLog.getOperationContent(), operationLog.getRequestUrl(), operationLog.getRequestMethod(), operationLog.getRequestParams(), operationLog.getClientIp(), operationLog.getStatus(), operationLog.getErrorMessage(), operationLog.getCreateTime(), operationLog.getUpdateTime(), operationLog.getCreatorId(), operationLog.getUpdaterId(), operationLog.getDeleted(), operationLog.getVersion());
    }

    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        return update(conn, DELETE_SQL, id);
    }

    @Override
    public int update(Connection conn, OperationLog operationLog) throws SQLException {
        setBaseEntityProperties(operationLog, false);
        return update(conn, UPDATE_SQL, operationLog.getUserId(), operationLog.getUserName(), operationLog.getOperationType(), operationLog.getOperationContent(), operationLog.getRequestUrl(), operationLog.getRequestMethod(), operationLog.getRequestParams(), operationLog.getClientIp(), operationLog.getStatus(), operationLog.getErrorMessage(), operationLog.getUpdateTime(), operationLog.getUpdaterId(), operationLog.getId(), operationLog.getVersion());
    }

    @Override
    public OperationLog selectById(Connection conn, Long id) throws SQLException {
        return queryForObject(conn, SELECT_BY_ID_SQL, id);
    }

    @Override
    public List<OperationLog> selectAll(Connection conn) throws SQLException {
        return queryForList(conn, SELECT_ALL_SQL);
    }

    @Override
    public List<OperationLog> getLogsByUserId(Long userId) {
        try (Connection conn = getConnection()) {
            return queryForList(conn, SELECT_BY_USER_ID_SQL, userId);
        } catch (SQLException e) {
            logger.error("根据用户ID获取操作日志失败: " + e.getMessage(), e);
            return null;
        }
    }

    @Override
    public List<OperationLog> getLogsByOperationType(String operationType) {
        try (Connection conn = getConnection()) {
            return queryForList(conn, SELECT_BY_OPERATION_TYPE_SQL, operationType);
        } catch (SQLException e) {
            logger.error("根据操作类型获取操作日志失败: " + e.getMessage(), e);
            return null;
        }
    }

    @Override
    public List<OperationLog> getLogsByStatus(Integer status) {
        try (Connection conn = getConnection()) {
            return queryForList(conn, SELECT_BY_STATUS_SQL, status);
        } catch (SQLException e) {
            logger.error("根据状态获取操作日志失败: " + e.getMessage(), e);
            return null;
        }
    }
}