package com.smartcommunity.service;

import com.smartcommunity.model.Visitor;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 访客服务接口
 * 定义访客相关的业务逻辑方法
 */
public interface VisitorService {
    /**
     * 添加访客记录
     * @param visitor 访客对象
     * @return 添加是否成功
     * @throws SQLException SQLException
     */
    boolean addVisitor(Visitor visitor) throws SQLException;

    /**
     * 根据ID删除访客记录
     * @param id 访客ID
     * @return 删除是否成功
     * @throws SQLException SQLException
     */
    boolean deleteVisitorById(Long id) throws SQLException;

    /**
     * 更新访客记录
     * @param visitor 访客对象
     * @return 更新是否成功
     * @throws SQLException SQLException
     */
    boolean updateVisitor(Visitor visitor) throws SQLException;

    /**
     * 根据ID查询访客记录
     * @param id 访客ID
     * @return 访客对象
     * @throws SQLException SQLException
     */
    Visitor getVisitorById(Long id) throws SQLException;

    /**
     * 查询所有访客记录
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> getAllVisitors() throws SQLException;

    /**
     * 根据居民ID查询访客记录
     * @param residentId 居民ID
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> getVisitorsByResidentId(Long residentId) throws SQLException;

    /**
     * 根据手机号查询访客记录
     * @param phone 手机号
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> getVisitorsByPhone(String phone) throws SQLException;

    /**
     * 根据来访时间范围查询访客记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> getVisitorsByVisitTimeRange(Date startTime, Date endTime) throws SQLException;

    /**
     * 分页查询访客记录
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> getVisitorsByPage(int pageNum, int pageSize) throws SQLException;

    /**
     * 获取访客记录总数
     * @return 访客记录总数
     * @throws SQLException SQLException
     */
    int getVisitorsCount() throws SQLException;

    /**
     * 根据居民ID和来访时间范围查询访客记录
     * @param residentId 居民ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 访客列表
     * @throws SQLException SQLException
     */
    List<Visitor> getVisitorsByResidentIdAndTimeRange(Long residentId, Date startTime, Date endTime) throws SQLException;
}
