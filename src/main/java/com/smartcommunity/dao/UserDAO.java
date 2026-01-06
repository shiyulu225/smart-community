package com.smartcommunity.dao;

import com.smartcommunity.model.User;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 用户DAO接口
 * 定义用户相关的数据库操作方法
 */
public interface UserDAO extends BaseDAO<User> {
    /**
     * 查询所有用户
     * @param conn 数据库连接
     * @return 用户列表
     * @throws SQLException SQLException
     */
    List<User> selectAll(Connection conn) throws SQLException;
    /**
     * 根据用户名查询用户
     * @param conn 数据库连接
     * @param username 用户名
     * @return User
     * @throws SQLException SQLException
     */
    User selectByUsername(Connection conn, String username) throws SQLException;

    /**
     * 根据手机号查询用户
     * @param conn 数据库连接
     * @param phone 手机号
     * @return User
     * @throws SQLException SQLException
     */
    User selectByPhone(Connection conn, String phone) throws SQLException;



    /**
     * 根据角色查询用户
     * @param conn 数据库连接
     * @param role 角色
     * @return 用户列表
     * @throws SQLException SQLException
     */
    List<User> selectByRole(Connection conn, int role) throws SQLException;

    /**
     * 根据实名认证状态查询用户
     * @param conn 数据库连接
     * @param authStatus 认证状态
     * @return 用户列表
     * @throws SQLException SQLException
     */
    List<User> selectByAuthStatus(Connection conn, int authStatus) throws SQLException;

    /**
     * 根据房间号查询居民
     * @param conn 数据库连接
     * @param buildingNo 楼栋号
     * @param unitNo 单元号
     * @param roomNo 房间号
     * @return User
     * @throws SQLException SQLException
     */
    User selectResidentByRoom(Connection conn, String buildingNo, String unitNo, String roomNo) throws SQLException;

    /**
     * 查询物业所属的管理员
     * @param conn 数据库连接
     * @param propertyId 物业ID
     * @return 用户列表
     * @throws SQLException SQLException
     */
    List<User> selectPropertyAdmins(Connection conn, int propertyId) throws SQLException;

    /**
     * 根据服务类型查询服务商
     * @param conn 数据库连接
     * @param serviceType 服务类型
     * @return 用户列表
     * @throws SQLException SQLException
     */
    List<User> selectServiceProvidersByType(Connection conn, String serviceType) throws SQLException;

    /**
     * 更新用户密码
     * @param conn 数据库连接
     * @param id 用户ID
     * @param password 新密码
     * @param salt 盐值
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updatePassword(Connection conn, Long id, String password, String salt) throws SQLException;

    /**
     * 更新用户状态
     * @param conn 数据库连接
     * @param id 用户ID
     * @param status 状态
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateStatus(Connection conn, Long id, int status) throws SQLException;

    /**
     * 更新用户实名认证状态
     * @param conn 数据库连接
     * @param id 用户ID
     * @param authStatus 认证状态
     * @param authRemark 认证备注
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateAuthStatus(Connection conn, Long id, int authStatus, String authRemark) throws SQLException;
    
    /**
     * 更新用户实名认证信息（包含身份证号和图片）
     * @param conn 数据库连接
     * @param id 用户ID
     * @param idCard 身份证号
     * @param idCardImg 身份证图片路径
     * @param authStatus 认证状态
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateRealNameAuth(Connection conn, Long id, String idCard, String idCardImg, int authStatus) throws SQLException;

    /**
     * 更新用户最后登录信息
     * @param conn 数据库连接
     * @param id 用户ID
     * @param lastLoginTime 最后登录时间
     * @param lastLoginIp 最后登录IP
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateLoginInfo(Connection conn, Long id, java.util.Date lastLoginTime, String lastLoginIp) throws SQLException;

    /**
     * 根据条件分页查询用户
     * @param conn 数据库连接
     * @param role 角色（可选）
     * @param authStatus 认证状态（可选）
     * @param keyword 关键字（用户名、手机号、真实姓名）
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 用户列表
     * @throws SQLException SQLException
     */
    List<User> selectByCondition(Connection conn, Integer role, Integer authStatus, String keyword, int start, int pageSize) throws SQLException;

    /**
     * 根据条件查询用户总数
     * @param conn 数据库连接
     * @param role 角色（可选）
     * @param authStatus 认证状态（可选）
     * @param keyword 关键字（用户名、手机号、真实姓名）
     * @return 用户总数
     * @throws SQLException SQLException
     */
    long countByCondition(Connection conn, Integer role, Integer authStatus, String keyword) throws SQLException;
    
    /**
     * 查询评分最高的服务提供商
     * @param conn 数据库连接
     * @param limit 查询数量
     * @return 服务提供商列表
     * @throws SQLException SQLException
     */
    List<User> getTopRatedServiceProviders(Connection conn, int limit) throws SQLException;
}