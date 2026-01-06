package com.smartcommunity.service;

import com.smartcommunity.model.User;

import java.sql.SQLException;
import java.util.List;

/**
 * 用户服务接口
 * 定义用户相关的业务逻辑方法
 */
public interface UserService {
    /**
     * 用户注册
     * @param user 用户对象
     * @return 注册成功的用户ID
     * @throws SQLException SQLException
     */
    Long register(User user) throws SQLException;

    /**
     * 用户登录
     * @param username 用户名/手机号/邮箱
     * @param password 密码
     * @return 登录成功的用户对象
     * @throws SQLException SQLException
     */
    User login(String username, String password, String lastLoginIp) throws SQLException;

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户对象
     * @throws SQLException SQLException
     */
    User getUserById(Long id) throws SQLException;

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     * @throws SQLException SQLException
     */
    User getUserByUsername(String username) throws SQLException;

    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户对象
     * @throws SQLException SQLException
     */
    User getUserByPhone(String phone) throws SQLException;

    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 更新是否成功
     * @throws SQLException SQLException
     */
    boolean updateUser(User user) throws SQLException;

    /**
     * 实名认证申请
     * @param userId 用户ID
     * @param realName 真实姓名
     * @param idCard 身份证号
     * @return 申请是否成功
     * @throws SQLException SQLException
     */
    boolean applyRealNameAuth(Long userId, String realName, String idCard) throws SQLException;
    
    /**
     * 实名认证申请（包含身份证图片）
     * @param userId 用户ID
     * @param realName 真实姓名
     * @param idCard 身份证号
     * @param idCardImg 身份证图片路径
     * @return 申请是否成功
     * @throws SQLException SQLException
     */
    boolean applyRealNameAuthWithImage(Long userId, String realName, String idCard, String idCardImg) throws SQLException;

    /**
     * 处理实名认证审核
     * @param userId 用户ID
     * @param authStatus 审核结果状态
     * @param authRemark 审核备注
     * @return 处理是否成功
     * @throws SQLException SQLException
     */
    boolean handleRealNameAuth(Long userId, int authStatus, String authRemark) throws SQLException;

    /**
     * 重置密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 重置是否成功
     * @throws SQLException SQLException
     */
    boolean resetPassword(Long userId, String newPassword) throws SQLException;
    
    /**
     * 根据服务类型查询服务商
     * @param conn 数据库连接
     * @param serviceType 服务类型
     * @return 服务商列表
     * @throws SQLException SQLException
     */
    List<User> selectServiceProvidersByType(java.sql.Connection conn, String serviceType) throws SQLException;
    
    /**
     * 获取评分最高的服务商
     * @param conn 数据库连接
     * @param limit 返回数量限制
     * @return 服务商列表
     * @throws SQLException SQLException
     */
    List<User> getTopRatedServiceProviders(java.sql.Connection conn, int limit) throws SQLException;

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改是否成功
     * @throws SQLException SQLException
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword) throws SQLException;

    /**
     * 更新用户状态
     * @param userId 用户ID
     * @param status 用户状态
     * @return 操作是否成功
     * @throws SQLException SQLException
     */
    boolean updateUserStatus(Long userId, int status) throws SQLException;
    
    /**
     * 删除用户
     * @param userId 用户ID
     * @return 操作是否成功
     * @throws SQLException SQLException
     */
    boolean deleteUser(Long userId) throws SQLException;

    /**
     * 查询所有居民用户
     * @return 居民用户列表
     * @throws SQLException SQLException
     */
    List<User> getAllResidents() throws SQLException;
    
    /**
     * 搜索居民用户
     * @param searchKey 搜索关键词
     * @return 居民用户列表
     * @throws SQLException SQLException
     */
    List<User> searchResidents(String searchKey) throws SQLException;

    /**
     * 查询所有物业管理员
     * @return 物业管理员列表
     * @throws SQLException SQLException
     */
    List<User> getAllPropertyAdmins() throws SQLException;

    /**
     * 查询所有服务商
     * @return 服务商列表
     * @throws SQLException SQLException
     */
    List<User> getAllServiceProviders() throws SQLException;

    /**
     * 根据房间号查询居民
     * @param buildingNo 楼栋号
     * @param unitNo 单元号
     * @param roomNo 房间号
     * @return 居民用户对象
     * @throws SQLException SQLException
     */
    User getResidentByRoom(String buildingNo, String unitNo, String roomNo) throws SQLException;

    /**
     * 根据服务类型查询服务商
     * @param serviceType 服务类型
     * @return 服务商列表
     * @throws SQLException SQLException
     */
    List<User> getServiceProvidersByType(String serviceType) throws SQLException;

    /**
     * 验证用户身份
     * @param userId 用户ID
     * @param password 密码
     * @return 验证是否通过
     * @throws SQLException SQLException
     */
    boolean verifyUser(Long userId, String password) throws SQLException;

    /**
     * 更新用户登录信息
     * @param userId 用户ID
     * @param lastLoginIp 最后登录IP
     * @return 更新是否成功
     * @throws SQLException SQLException
     */
    boolean updateLoginInfo(Long userId, String lastLoginIp) throws SQLException;

    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return 是否存在
     * @throws SQLException SQLException
     */
    boolean isUsernameExists(String username) throws SQLException;

    /**
     * 检查用户名是否已存在（使用指定的数据库连接）
     * @param conn 数据库连接
     * @param username 用户名
     * @return 是否存在
     * @throws SQLException SQLException
     */
    boolean isUsernameExists(java.sql.Connection conn, String username) throws SQLException;

    /**
     * 检查手机号是否已存在
     * @param phone 手机号
     * @return 是否存在
     * @throws SQLException SQLException
     */
    boolean isPhoneExists(String phone) throws SQLException;

    /**
     * 检查手机号是否已存在（使用指定的数据库连接）
     * @param conn 数据库连接
     * @param phone 手机号
     * @return 是否存在
     * @throws SQLException SQLException
     */
    boolean isPhoneExists(java.sql.Connection conn, String phone) throws SQLException;

    /**
     * 检查邮箱是否已存在
     * @param email 邮箱
     * @return 是否存在
     * @throws SQLException SQLException
     */

    /**
     * 获取所有用户
     * @return 用户列表
     * @throws SQLException SQLException
     */
    List<User> getAllUsers() throws SQLException;
}