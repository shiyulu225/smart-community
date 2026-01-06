package com.smartcommunity.service;

import com.smartcommunity.model.UserProperty;

import java.sql.SQLException;
import java.util.List;

/**
 * 物业费服务接口
 */
public interface UserPropertyService {
    /**
     * 根据用户ID查询未缴物业费
     * @param userId 用户ID
     * @return 未缴物业费列表
     * @throws SQLException SQLException
     */
    List<UserProperty> getUnpaidPropertiesByUserId(Long userId) throws SQLException;
    
    /**
     * 根据用户ID查询物业费记录
     * @param userId 用户ID
     * @param status 状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 物业费记录列表
     * @throws SQLException SQLException
     */
    List<UserProperty> getPropertiesByUserId(Long userId, Integer status, Integer limit, Integer offset) throws SQLException;
    
    /**
     * 统计用户物业费记录数
     * @param userId 用户ID
     * @param status 状态（可为null）
     * @return 记录数
     * @throws SQLException SQLException
     */
    long countPropertiesByUserId(Long userId, Integer status) throws SQLException;
    
    /**
     * 根据ID查询物业费
     * @param id 物业费ID
     * @return 物业费对象
     * @throws SQLException SQLException
     */
    UserProperty getPropertyById(Long id) throws SQLException;
    
    /**
     * 处理物业费缴纳
     * @param propertyId 物业费ID
     * @param userId 用户ID
     * @return 是否缴纳成功
     * @throws SQLException SQLException
     */
    boolean payPropertyFee(Long propertyId, Long userId) throws SQLException;
    
    /**
     * 创建物业费记录
     * @param property 物业费对象
     * @return 创建后的物业费ID
     * @throws SQLException SQLException
     */
    Long createProperty(UserProperty property) throws SQLException;
    
    /**
     * 更新物业费记录
     * @param property 物业费对象
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateProperty(UserProperty property) throws SQLException;
}