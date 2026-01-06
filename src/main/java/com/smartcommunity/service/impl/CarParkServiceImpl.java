package com.smartcommunity.service.impl;

import com.smartcommunity.dao.CarParkDAO;
import com.smartcommunity.dao.impl.CarParkDAOImpl;
import com.smartcommunity.model.CarPark;
import com.smartcommunity.service.CarParkService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 停车位服务实现类
 */
public class CarParkServiceImpl implements CarParkService {
    private static final Logger logger = LogManager.getLogger(CarParkServiceImpl.class);
    private CarParkDAO carParkDAO = new CarParkDAOImpl();

    @Override
    public boolean addCarPark(CarPark carPark) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查停车位编号是否存在
            if (isNumberExists(carPark.getNumber())) {
                throw new SQLException("停车位编号已存在");
            }

            // 设置默认值
            carPark.setCreateTime(new Date());
            carPark.setUpdateTime(new Date());
            carPark.setDeleted(0);
            carPark.setVersion(1);

            // 插入停车位数据
            int result = carParkDAO.insert(conn, carPark);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("添加停车位失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean deleteCarParkById(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 软删除停车位
            int result = carParkDAO.deleteById(conn, id);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("删除停车位失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean updateCarPark(CarPark carPark) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查停车位是否存在
            CarPark existingCarPark = carParkDAO.selectById(conn, carPark.getId());
            if (existingCarPark == null) {
                throw new SQLException("停车位不存在");
            }

            // 如果修改了编号，检查新编号是否存在
            if (!existingCarPark.getNumber().equals(carPark.getNumber()) && isNumberExists(carPark.getNumber())) {
                throw new SQLException("停车位编号已存在");
            }

            // 更新时间
            carPark.setUpdateTime(new Date());

            // 更新停车位数据
            int result = carParkDAO.update(conn, carPark);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("更新停车位失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public CarPark getCarParkById(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return carParkDAO.selectById(conn, id);
        } catch (SQLException e) {
            logger.error("根据ID查询停车位失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public CarPark getCarParkByNumber(String number) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return carParkDAO.selectByNumber(conn, number);
        } catch (SQLException e) {
            logger.error("根据编号查询停车位失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<CarPark> getAllCarParks() throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return carParkDAO.selectAll(conn);
        } catch (SQLException e) {
            logger.error("查询所有停车位失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<CarPark> getCarParksByStatus(int status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return carParkDAO.selectByStatus(conn, status);
        } catch (SQLException e) {
            logger.error("根据状态查询停车位失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<CarPark> getAvailableCarParks() throws SQLException {
        return getCarParksByStatus(CarPark.STATUS_AVAILABLE);
    }

    @Override
    public List<CarPark> getOccupiedCarParks() throws SQLException {
        return getCarParksByStatus(CarPark.STATUS_OCCUPIED);
    }

    @Override
    public boolean updateCarParkStatus(Long id, int status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查停车位是否存在
            CarPark existingCarPark = carParkDAO.selectById(conn, id);
            if (existingCarPark == null) {
                throw new SQLException("停车位不存在");
            }

            // 更新状态和时间
            existingCarPark.setStatus(status);
            existingCarPark.setUpdateTime(new Date());

            // 更新停车位数据
            int result = carParkDAO.update(conn, existingCarPark);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("更新停车位状态失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean isNumberExists(String number) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            CarPark carPark = carParkDAO.selectByNumber(conn, number);
            return carPark != null;
        } catch (SQLException e) {
            logger.error("检查停车位编号是否存在失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}
