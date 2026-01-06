package com.smartcommunity.service;

import com.smartcommunity.model.CarPark;

import java.sql.SQLException;
import java.util.List;

/**
 * 停车位服务接口
 * 定义停车位相关的业务逻辑方法
 */
public interface CarParkService {
    /**
     * 添加停车位
     * @param carPark 停车位对象
     * @return 添加是否成功
     * @throws SQLException SQLException
     */
    boolean addCarPark(CarPark carPark) throws SQLException;

    /**
     * 根据ID删除停车位
     * @param id 停车位ID
     * @return 删除是否成功
     * @throws SQLException SQLException
     */
    boolean deleteCarParkById(Long id) throws SQLException;

    /**
     * 更新停车位信息
     * @param carPark 停车位对象
     * @return 更新是否成功
     * @throws SQLException SQLException
     */
    boolean updateCarPark(CarPark carPark) throws SQLException;

    /**
     * 根据ID查询停车位
     * @param id 停车位ID
     * @return 停车位对象
     * @throws SQLException SQLException
     */
    CarPark getCarParkById(Long id) throws SQLException;

    /**
     * 根据编号查询停车位
     * @param number 停车位编号
     * @return 停车位对象
     * @throws SQLException SQLException
     */
    CarPark getCarParkByNumber(String number) throws SQLException;

    /**
     * 查询所有停车位
     * @return 停车位列表
     * @throws SQLException SQLException
     */
    List<CarPark> getAllCarParks() throws SQLException;

    /**
     * 根据状态查询停车位
     * @param status 停车位状态
     * @return 停车位列表
     * @throws SQLException SQLException
     */
    List<CarPark> getCarParksByStatus(int status) throws SQLException;

    /**
     * 查询所有空闲停车位
     * @return 空闲停车位列表
     * @throws SQLException SQLException
     */
    List<CarPark> getAvailableCarParks() throws SQLException;

    /**
     * 查询所有已占用停车位
     * @return 已占用停车位列表
     * @throws SQLException SQLException
     */
    List<CarPark> getOccupiedCarParks() throws SQLException;

    /**
     * 更新停车位状态
     * @param id 停车位ID
     * @param status 停车位状态
     * @return 更新是否成功
     * @throws SQLException SQLException
     */
    boolean updateCarParkStatus(Long id, int status) throws SQLException;

    /**
     * 检查停车位编号是否存在
     * @param number 停车位编号
     * @return 是否存在
     * @throws SQLException SQLException
     */
    boolean isNumberExists(String number) throws SQLException;
}
