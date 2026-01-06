package com.smartcommunity.dao;

import com.smartcommunity.model.CarPark;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 停车位DAO接口
 * 定义停车位相关的数据库操作方法
 */
public interface CarParkDAO extends BaseDAO<CarPark> {
    /**
     * 查询所有停车位
     * @param conn 数据库连接
     * @return 停车位列表
     * @throws SQLException SQLException
     */
    List<CarPark> selectAll(Connection conn) throws SQLException;
    
    /**
     * 根据状态查询停车位
     * @param conn 数据库连接
     * @param status 状态（0：空闲，1：已占用）
     * @return 停车位列表
     * @throws SQLException SQLException
     */
    List<CarPark> selectByStatus(Connection conn, int status) throws SQLException;
    
    /**
     * 根据编号查询停车位
     * @param conn 数据库连接
     * @param number 停车位编号
     * @return 停车位对象
     * @throws SQLException SQLException
     */
    CarPark selectByNumber(Connection conn, String number) throws SQLException;
}