package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.VisitorDAO;
import com.smartcommunity.model.Visitor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 访客DAO实现类
 */
public class VisitorDAOImpl extends BaseDAOImpl<Visitor> implements VisitorDAO {
    private static final Logger logger = LogManager.getLogger(VisitorDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `visitor` (name, phone, visit_time, resident_id, remark, create_time, update_time, creator_id, updater_id, deleted, version) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String DELETE_SQL = "UPDATE `visitor` SET deleted = 1, update_time = ? WHERE id = ? AND deleted = 0";

    private static final String UPDATE_SQL = "UPDATE `visitor` SET name = ?, phone = ?, visit_time = ?, resident_id = ?, remark = ?, update_time = ?, updater_id = ?, version = version + 1 WHERE id = ? AND version = ? AND deleted = 0";

    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `visitor` WHERE id = ? AND deleted = 0";

    private static final String SELECT_ALL_SQL = "SELECT * FROM `visitor` WHERE deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_RESIDENT_ID_SQL = "SELECT * FROM `visitor` WHERE resident_id = ? AND deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_PHONE_SQL = "SELECT * FROM `visitor` WHERE phone = ? AND deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_VISIT_TIME_RANGE_SQL = "SELECT * FROM `visitor` WHERE visit_time BETWEEN ? AND ? AND deleted = 0 ORDER BY create_time DESC";
    
    private static final String SELECT_BY_RESIDENT_ID_AND_TIME_RANGE_SQL = "SELECT * FROM `visitor` WHERE resident_id = ? AND visit_time BETWEEN ? AND ? AND deleted = 0 ORDER BY create_time DESC";
    
    private static final String SELECT_BY_PAGE_SQL = "SELECT * FROM `visitor` WHERE deleted = 0 ORDER BY create_time DESC LIMIT ?, ?";
    
    private static final String SELECT_COUNT_SQL = "SELECT COUNT(*) FROM `visitor` WHERE deleted = 0";

    /**
     * 插入访客数据
     * @param conn 数据库连接
     * @param entity 访客对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, Visitor entity) throws SQLException {
        try {
            setBaseEntityProperties(entity, true);
            // 使用updateWithGeneratedKeys来获取自动生成的主键
            return updateWithGeneratedKeys(conn, INSERT_SQL, entity,
                    entity.getName(), entity.getPhone(), entity.getVisitTime(),
                    entity.getResidentId(), entity.getRemark(),
                    entity.getCreateTime(), entity.getUpdateTime(), entity.getCreatorId(),
                    entity.getUpdaterId(), entity.getDeleted(), entity.getVersion());
        } catch (SQLException e) {
            logger.error("插入访客数据失败: " + e.getMessage(), e);
            logger.error("插入参数详情: name={}, phone={}, visitTime={}, residentId={}, remark={}",
                entity.getName(), entity.getPhone(), entity.getVisitTime(), entity.getResidentId(), entity.getRemark());
            throw e;
        }
    }

    /**
     * 根据ID删除访客记录
     * @param conn 数据库连接
     * @param id 访客ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        try {
            return update(conn, DELETE_SQL, new java.util.Date(), id);
        } catch (SQLException e) {
            logger.error("删除访客记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新访客数据
     * @param conn 数据库连接
     * @param entity 访客对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, Visitor entity) throws SQLException {
        try {
            setBaseEntityProperties(entity, false);
            return update(conn, UPDATE_SQL,
                    entity.getName(), entity.getPhone(), entity.getVisitTime(),
                    entity.getResidentId(), entity.getRemark(),
                    entity.getUpdateTime(), entity.getUpdaterId(), entity.getId(), entity.getVersion());
        } catch (SQLException e) {
            logger.error("更新访客数据失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID查询访客
     * @param conn 数据库连接
     * @param id 访客ID
     * @return 访客对象
     * @throws SQLException SQLException
     */
    @Override
    public Visitor selectById(Connection conn, Long id) throws SQLException {
        try {
            return queryForObject(conn, SELECT_BY_ID_SQL, id);
        } catch (SQLException e) {
            logger.error("根据ID查询访客失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 查询所有访客
     * @param conn 数据库连接
     * @return 访客列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Visitor> selectAll(Connection conn) throws SQLException {
        try {
            return query(conn, SELECT_ALL_SQL);
        } catch (SQLException e) {
            logger.error("查询所有访客失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据居民ID查询访客记录
     * @param conn 数据库连接
     * @param residentId 居民ID
     * @return 访客列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Visitor> selectByResidentId(Connection conn, Long residentId) throws SQLException {
        try {
            return query(conn, SELECT_BY_RESIDENT_ID_SQL, residentId);
        } catch (SQLException e) {
            logger.error("根据居民ID查询访客记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据手机号查询访客记录
     * @param conn 数据库连接
     * @param phone 手机号
     * @return 访客列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Visitor> selectByPhone(Connection conn, String phone) throws SQLException {
        try {
            return query(conn, SELECT_BY_PHONE_SQL, phone);
        } catch (SQLException e) {
            logger.error("根据手机号查询访客记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据来访时间范围查询访客记录
     * @param conn 数据库连接
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 访客列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Visitor> selectByVisitTimeRange(Connection conn, Date startTime, Date endTime) throws SQLException {
        try {
            return query(conn, SELECT_BY_VISIT_TIME_RANGE_SQL, startTime, endTime);
        } catch (SQLException e) {
            logger.error("根据来访时间范围查询访客记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<Visitor> selectByResidentIdAndTimeRange(Connection conn, Long residentId, Date startTime, Date endTime) throws SQLException {
        try {
            return query(conn, SELECT_BY_RESIDENT_ID_AND_TIME_RANGE_SQL, residentId, startTime, endTime);
        } catch (SQLException e) {
            logger.error("根据居民ID和时间范围查询访客记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<Visitor> selectByPage(Connection conn, int startIndex, int pageSize) throws SQLException {
        try {
            return query(conn, SELECT_BY_PAGE_SQL, startIndex, pageSize);
        } catch (SQLException e) {
            logger.error("分页查询访客记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public int selectCount(Connection conn) throws SQLException {
        try {
            return (int) getCount(conn, SELECT_COUNT_SQL);
        } catch (SQLException e) {
            logger.error("查询访客记录总数失败: " + e.getMessage(), e);
            throw e;
        }
    }
}