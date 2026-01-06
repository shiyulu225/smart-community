package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.CarParkDAO;
import com.smartcommunity.model.CarPark;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 停车位DAO实现类
 */
public class CarParkDAOImpl extends BaseDAOImpl<CarPark> implements CarParkDAO {
    private static final Logger logger = LogManager.getLogger(CarParkDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `car_park` (number, status, remark, create_time, update_time, creator_id, updater_id, deleted, version) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String DELETE_SQL = "UPDATE `car_park` SET deleted = 1, update_time = ? WHERE id = ? AND deleted = 0";

    private static final String UPDATE_SQL = "UPDATE `car_park` SET number = ?, status = ?, remark = ?, update_time = ?, updater_id = ?, version = version + 1 WHERE id = ? AND version = ? AND deleted = 0";

    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `car_park` WHERE id = ? AND deleted = 0";

    private static final String SELECT_ALL_SQL = "SELECT * FROM `car_park` WHERE deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_STATUS_SQL = "SELECT * FROM `car_park` WHERE status = ? AND deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_NUMBER_SQL = "SELECT * FROM `car_park` WHERE number = ? AND deleted = 0";

    /**
     * 插入停车位数据
     * @param conn 数据库连接
     * @param entity 停车位对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, CarPark entity) throws SQLException {
        try {
            setBaseEntityProperties(entity, true);
            return update(conn, INSERT_SQL,
                    entity.getNumber(), entity.getStatus(), entity.getRemark(),
                    entity.getCreateTime(), entity.getUpdateTime(), entity.getCreatorId(),
                    entity.getUpdaterId(), entity.getDeleted(), entity.getVersion());
        } catch (SQLException e) {
            logger.error("插入停车位数据失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID删除停车位
     * @param conn 数据库连接
     * @param id 停车位ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        try {
            return update(conn, DELETE_SQL, new java.util.Date(), id);
        } catch (SQLException e) {
            logger.error("删除停车位数据失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新停车位数据
     * @param conn 数据库连接
     * @param entity 停车位对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, CarPark entity) throws SQLException {
        try {
            setBaseEntityProperties(entity, false);
            return update(conn, UPDATE_SQL,
                    entity.getNumber(), entity.getStatus(), entity.getRemark(),
                    entity.getUpdateTime(), entity.getUpdaterId(), entity.getId(), entity.getVersion());
        } catch (SQLException e) {
            logger.error("更新停车位数据失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID查询停车位
     * @param conn 数据库连接
     * @param id 停车位ID
     * @return 停车位对象
     * @throws SQLException SQLException
     */
    @Override
    public CarPark selectById(Connection conn, Long id) throws SQLException {
        try {
            return queryForObject(conn, SELECT_BY_ID_SQL, id);
        } catch (SQLException e) {
            logger.error("根据ID查询停车位失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 查询所有停车位
     * @param conn 数据库连接
     * @return 停车位列表
     * @throws SQLException SQLException
     */
    @Override
    public List<CarPark> selectAll(Connection conn) throws SQLException {
        try {
            return query(conn, SELECT_ALL_SQL);
        } catch (SQLException e) {
            logger.error("查询所有停车位失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据状态查询停车位
     * @param conn 数据库连接
     * @param status 状态
     * @return 停车位列表
     * @throws SQLException SQLException
     */
    @Override
    public List<CarPark> selectByStatus(Connection conn, int status) throws SQLException {
        try {
            return query(conn, SELECT_BY_STATUS_SQL, status);
        } catch (SQLException e) {
            logger.error("根据状态查询停车位失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据编号查询停车位
     * @param conn 数据库连接
     * @param number 停车位编号
     * @return 停车位对象
     * @throws SQLException SQLException
     */
    @Override
    public CarPark selectByNumber(Connection conn, String number) throws SQLException {
        try {
            return queryForObject(conn, SELECT_BY_NUMBER_SQL, number);
        } catch (SQLException e) {
            logger.error("根据编号查询停车位失败: " + e.getMessage(), e);
            throw e;
        }
    }
}