package com.smartcommunity.dao;

import com.smartcommunity.model.Visitor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 访客DAO接口
 * 定义访客相关的数据库操作方法
 */
public interface VisitorDAO extends BaseDAO<Visitor> {
    /**
     * 查询所有访客记录
     * @param conn 数据库连接
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> selectAll(Connection conn) throws SQLException;
    
    /**
     * 根据居民ID查询访客记录
     * @param conn 数据库连接
     * @param residentId 居民ID
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> selectByResidentId(Connection conn, Long residentId) throws SQLException;
    
    /**
     * 根据手机号查询访客记录
     * @param conn 数据库连接
     * @param phone 手机号
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> selectByPhone(Connection conn, String phone) throws SQLException;
    
    /**
     * 根据来访时间范围查询访客记录
     * @param conn 数据库连接
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> selectByVisitTimeRange(Connection conn, Date startTime, Date endTime) throws SQLException;
    
    /**
     * 根据居民ID和来访时间范围查询访客记录
     * @param conn 数据库连接
     * @param residentId 居民ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> selectByResidentIdAndTimeRange(Connection conn, Long residentId, Date startTime, Date endTime) throws SQLException;
    
    /**
     * 分页查询访客记录
     * @param conn 数据库连接
     * @param startIndex 起始索引
     * @param pageSize 每页数量
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> selectByPage(Connection conn, int startIndex, int pageSize) throws SQLException;
    
    /**
     * 查询访客记录总数
     * @param conn 数据库连接
     * @return 访客记录总数
     * @throws SQLException SQLException
     */
    int selectCount(Connection conn) throws SQLException;
}