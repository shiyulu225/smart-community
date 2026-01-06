package com.smartcommunity.service.impl;

import com.smartcommunity.dao.UserDAO;
import com.smartcommunity.dao.impl.UserDAOImpl;
import com.smartcommunity.model.User;
import com.smartcommunity.service.UserService;
import com.smartcommunity.utils.DBUtil;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 用户服务实现类
 */
public class UserServiceImpl implements UserService {
    private static final Logger logger = LogManager.getLogger(UserServiceImpl.class);
    private UserDAO userDAO = new UserDAOImpl();

    /**
     * 用户注册
     * @param user 用户对象
     * @return 注册成功的用户ID
     * @throws SQLException SQLException
     */
    @Override
    public Long register(User user) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查用户名是否存在
        if (isUsernameExists(conn, user.getUsername())) {
            throw new SQLException("用户名已存在");
        }

        // 检查手机号是否存在
        if (isPhoneExists(conn, user.getPhone())) {
            throw new SQLException("手机号已被注册");
        }

            // 密码加密
            String salt = generateSalt();
            String encryptedPassword = encryptPassword(user.getPassword(), salt);
            user.setPassword(encryptedPassword);
            user.setSalt(salt);

            // 设置默认值
            user.setCreateTime(new Date());
            user.setUpdateTime(new Date());
            user.setDeleted(0);
            user.setVersion(1);
            user.setStatus(1); // 默认为启用状态
            user.setAuthStatus(User.AUTH_STATUS_UNAUTHORIZED); // 默认为未实名认证
            user.setLoginCount(0);
            // 使用前端传入的角色值，如果没有传入或角色值无效则默认为居民角色
            int role = user.getRole();
            logger.debug("前端传入的角色值: {}, 类型: {}", role, (role == 0 ? "可能为空值" : "int类型"));
            if (role != User.ROLE_RESIDENT && role != User.ROLE_PROPERTY && role != User.ROLE_SERVICE_PROVIDER) {
                logger.debug("角色值无效，设置为默认值: {}", User.ROLE_RESIDENT);
                user.setRole(User.ROLE_RESIDENT);
            }
            // 设置真实姓名，确保不为null
            user.setRealName(user.getRealName() != null ? user.getRealName() : "");

            // 设置其他可能的空值字段，将空字符串或null转换为null
            user.setIdCard(user.getIdCard() != null && !user.getIdCard().trim().isEmpty() ? user.getIdCard() : null);
            user.setIdCardImg(user.getIdCardImg() != null && !user.getIdCardImg().trim().isEmpty() ? user.getIdCardImg() : null);
            // 设置居民特有字段，将空字符串或null转换为null
            user.setBuildingNo(user.getBuildingNo() != null && !user.getBuildingNo().trim().isEmpty() ? user.getBuildingNo() : null);
            user.setUnitNo(user.getUnitNo() != null && !user.getUnitNo().trim().isEmpty() ? user.getUnitNo() : null);
            user.setRoomNo(user.getRoomNo() != null && !user.getRoomNo().trim().isEmpty() ? user.getRoomNo() : null);
            // 设置物业管理员特有字段，将空字符串或null转换为null
            user.setDepartment(user.getDepartment() != null && !user.getDepartment().trim().isEmpty() ? user.getDepartment() : null);
            user.setPosition(user.getPosition() != null && !user.getPosition().trim().isEmpty() ? user.getPosition() : null);
            // 设置服务商特有字段，将空字符串或null转换为null
            user.setCompanyName(user.getCompanyName() != null && !user.getCompanyName().trim().isEmpty() ? user.getCompanyName() : null);
            user.setServiceType(user.getServiceType() != null && !user.getServiceType().trim().isEmpty() ? user.getServiceType() : null);
            user.setContactPhone(user.getContactPhone() != null && !user.getContactPhone().trim().isEmpty() ? user.getContactPhone() : null);
            user.setAddress(user.getAddress() != null && !user.getAddress().trim().isEmpty() ? user.getAddress() : null);

            // 插入前记录用户数据详情
            logger.debug("准备插入用户数据 - username: {}, phone: {}, role: {}, status: {}", 
                user.getUsername(), user.getPhone(), user.getRole(), user.getStatus());
            
            // 插入用户数据
            int result = userDAO.insert(conn, user);
            
            logger.debug("用户数据插入结果 - result: {}", result);
            
            if (result > 0) {
                // 查询插入的用户ID
                String username = user.getUsername();
                User newUser = userDAO.selectByUsername(conn, username);
                DBUtil.commitTransaction(conn);
                logger.debug("用户注册成功，返回ID: {}", newUser.getId());
                return newUser.getId();
            } else {
                DBUtil.rollbackTransaction(conn);
                logger.error("用户注册失败，插入结果为: {}", result);
                throw new SQLException("用户注册失败");
            }
        } catch (SQLException e) {
            logger.error("用户注册失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 用户登录
     * @param username 用户名/手机号/邮箱
     * @param password 密码
     * @return 登录成功的用户对象
     * @throws SQLException SQLException
     */
    @Override
    public User login(String username, String password, String lastLoginIp) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            logger.debug("登录请求 - 用户名: {}, IP: {}", username, lastLoginIp);

            // 根据输入类型确定查询方式
        User user = null;
        if (username.matches("^1[3-9]\\d{9}$")) {
            // 手机号登录
            user = userDAO.selectByPhone(conn, username);
            logger.debug("通过手机号查询结果: {}", user != null ? "找到用户" : "未找到用户");
        } else {
            // 用户名登录
            user = userDAO.selectByUsername(conn, username);
            logger.debug("通过用户名查询结果: {}", user != null ? "找到用户" : "未找到用户");
        }

            if (user == null) {
                logger.debug("未找到用户: {}", username);
                throw new SQLException("用户不存在");
            }

            // 检查用户状态
            if (user.getStatus() == 0) {
                throw new SQLException("用户账号已被封禁");
            }

            // 密码验证
			String encryptedPassword = encryptPassword(password, user.getSalt());
			if (!encryptedPassword.equals(user.getPassword())) {
			    throw new SQLException("密码错误");
			}

            // 更新登录信息
            user.setLastLoginTime(new Date());
            user.setLastLoginIp(lastLoginIp);
            user.setLoginCount(user.getLoginCount() + 1);
            userDAO.updateLoginInfo(conn, user.getId(), user.getLastLoginTime(), user.getLastLoginIp());

            return user;
        } catch (SQLException e) {
            logger.error("用户登录失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户对象
     * @throws SQLException SQLException
     */
    @Override
    public User getUserById(Long id) throws SQLException {
        logger.debug("getUserById: 接收参数id = {}", id);
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            User user = userDAO.selectById(conn, id);
            logger.debug("getUserById: userDAO.selectById({}, {}) 返回 = {}", conn, id, user);
            return user;
        } catch (SQLException e) {
            logger.error("根据ID查询用户失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     * @throws SQLException SQLException
     */
    @Override
    public User getUserByUsername(String username) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userDAO.selectByUsername(conn, username);
        } catch (SQLException e) {
            logger.error("根据用户名查询用户失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户对象
     * @throws SQLException SQLException
     */
    @Override
    public User getUserByPhone(String phone) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userDAO.selectByPhone(conn, phone);
        } catch (SQLException e) {
            logger.error("根据手机号查询用户失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 更新是否成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean updateUser(User user) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 查询当前用户信息
            User currentUser = userDAO.selectById(conn, user.getId());
            if (currentUser == null) {
                throw new SQLException("用户不存在");
            }

            // 验证手机号格式
            if (!isValidPhone(user.getPhone())) {
                throw new SQLException("手机号格式不正确");
            }

            // 验证昵称长度
            if (!isValidNickname(user.getUsername())) {
                throw new SQLException("昵称长度必须在2-20个字符之间");
            }

            // 检查手机号是否被其他用户使用
            User phoneUser = userDAO.selectByPhone(conn, user.getPhone());
            if (phoneUser != null && !phoneUser.getId().equals(user.getId())) {
                throw new SQLException("手机号已被其他用户使用");
            }

            // 复制currentUser的所有非空字段到user对象
            user.setRealName(currentUser.getRealName() != null ? currentUser.getRealName() : "");
            user.setPassword(currentUser.getPassword());
            user.setSalt(currentUser.getSalt());
            user.setRole(currentUser.getRole());
            user.setAuthStatus(currentUser.getAuthStatus());
            user.setStatus(currentUser.getStatus());
            user.setLoginCount(currentUser.getLoginCount());
            
            // 设置更新时间和版本号
            user.setUpdateTime(new Date());
            user.setVersion(currentUser.getVersion());

            // 添加调试日志
            logger.info("Before update - user.getRealName(): " + user.getRealName());
            logger.info("Before update - user.getRealName() is null: " + (user.getRealName() == null));
            logger.info("Before update - currentUser.getRealName(): " + currentUser.getRealName());

            // 更新用户信息
            int result = userDAO.update(conn, user);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("更新用户信息失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 验证手机号格式
     * @param phone 手机号
     * @return 是否有效
     */
    private boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        // 手机号正则：1开头，11位数字
        String regex = "^1[3-9]\\d{9}$";
        return phone.matches(regex);
    }

    /**
     * 验证昵称长度
     * @param nickname 昵称
     * @return 是否有效
     */
    private boolean isValidNickname(String nickname) {
        if (nickname == null) {
            return false;
        }
        return nickname.length() >= 2 && nickname.length() <= 20;
    }

    /**
     * 实名认证申请
     * @param userId 用户ID
     * @param realName 真实姓名
     * @param idCard 身份证号
     * @return 申请是否成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean applyRealNameAuth(Long userId, String realName, String idCard) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 查询用户信息
            User user = userDAO.selectById(conn, userId);
            if (user == null) {
                throw new SQLException("用户不存在");
            }

            // 更新实名认证信息
            user.setRealName(realName);
            user.setIdCard(idCard);
            user.setAuthStatus(User.AUTH_STATUS_APPLYING);
            user.setUpdateTime(new Date());

            int result = userDAO.update(conn, user);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("实名认证申请失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 实名认证申请（包含身份证图片）
     * @param userId 用户ID
     * @param realName 真实姓名
     * @param idCard 身份证号
     * @param idCardImg 身份证图片路径
     * @return 申请是否成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean applyRealNameAuthWithImage(Long userId, String realName, String idCard, String idCardImg) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 查询用户信息
            User user = userDAO.selectById(conn, userId);
            if (user == null) {
                throw new SQLException("用户不存在");
            }

            // 验证身份证号格式（18位身份证）
            if (!isValidIdCard(idCard)) {
                throw new SQLException("身份证号格式不正确");
            }

            // 更新实名认证信息
            user.setRealName(realName);
            user.setIdCard(idCard);
            user.setIdCardImg(idCardImg);
            user.setAuthStatus(User.AUTH_STATUS_AUTHORIZED); // 直接设置为已认证
            user.setAuthTime(new Date());
            user.setUpdateTime(new Date());

            int result = userDAO.update(conn, user);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("实名认证申请失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 验证身份证号格式是否正确（18位身份证）
     * @param idCard 身份证号
     * @return 是否有效
     */
    private boolean isValidIdCard(String idCard) {
        if (idCard == null || idCard.length() != 18) {
            return false;
        }
        // 18位身份证正则表达式
        String regex = "^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$";
        return idCard.matches(regex);
    }

    /**
     * 处理实名认证审核
     * @param userId 用户ID
     * @param authStatus 审核结果状态
     * @param authRemark 审核备注
     * @return 处理是否成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean handleRealNameAuth(Long userId, int authStatus, String authRemark) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            User user = userDAO.selectById(conn, userId);
            if (user == null) {
                throw new SQLException("用户不存在");
            }

            // 更新实名认证状态
            user.setAuthStatus(authStatus);
            user.setAuthRemark(authRemark);
            if (authStatus == User.AUTH_STATUS_AUTHORIZED) {
                user.setAuthTime(new Date());
            }
            user.setUpdateTime(new Date());

            int result = userDAO.update(conn, user);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("实名认证审核处理失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 重置密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 重置是否成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean resetPassword(Long userId, String newPassword) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            User user = userDAO.selectById(conn, userId);
            if (user == null) {
                throw new SQLException("用户不存在");
            }

            // 密码加密
            String salt = generateSalt();
            String encryptedPassword = encryptPassword(newPassword, salt);

            // 更新密码
            int result = userDAO.updatePassword(conn, userId, encryptedPassword, salt);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("密码重置失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<User> selectServiceProvidersByType(Connection conn, String serviceType) throws SQLException {
        // 根据服务类型查询服务商
        return userDAO.selectServiceProvidersByType(conn, serviceType);
    }
    
    @Override
    public List<User> getTopRatedServiceProviders(Connection conn, int limit) throws SQLException {
        // 获取评分最高的服务商
        return userDAO.getTopRatedServiceProviders(conn, limit);
    }
    
    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改是否成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            User user = userDAO.selectById(conn, userId);
            if (user == null) {
                throw new SQLException("用户不存在");
            }

            // 验证旧密码
            String encryptedOldPassword = encryptPassword(oldPassword, user.getSalt());
            if (!encryptedOldPassword.equals(user.getPassword())) {
                throw new SQLException("旧密码错误");
            }

            // 密码加密
            String salt = generateSalt();
            String encryptedPassword = encryptPassword(newPassword, salt);

            // 更新密码
            int result = userDAO.updatePassword(conn, userId, encryptedPassword, salt);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("密码修改失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 封禁/解禁用户
     * @param userId 用户ID
     * @param status 用户状态
     * @return 操作是否成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean updateUserStatus(Long userId, int status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            int result = userDAO.updateStatus(conn, userId, status);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("更新用户状态失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 查询所有居民用户
     * @return 居民用户列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> getAllResidents() throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userDAO.selectByRole(conn, User.ROLE_RESIDENT);
        } catch (SQLException e) {
            logger.error("查询居民用户失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 搜索居民用户
     * @param searchKey 搜索关键词
     * @return 居民用户列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> searchResidents(String searchKey) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            // 使用selectByCondition方法，角色限定为居民，分页参数设为0获取所有结果
            return userDAO.selectByCondition(conn, User.ROLE_RESIDENT, null, searchKey, 0, Integer.MAX_VALUE);
        } catch (SQLException e) {
            logger.error("搜索居民用户失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 查询所有物业管理员
     * @return 物业管理员列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> getAllPropertyAdmins() throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userDAO.selectByRole(conn, User.ROLE_PROPERTY);
        } catch (SQLException e) {
            logger.error("查询物业管理员失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 查询所有服务商
     * @return 服务商列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> getAllServiceProviders() throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userDAO.selectByRole(conn, User.ROLE_SERVICE_PROVIDER);
        } catch (SQLException e) {
            logger.error("查询服务商失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 获取所有用户
     * @return 用户列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> getAllUsers() throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userDAO.selectAll(conn);
        } catch (SQLException e) {
            logger.error("查询所有用户失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 根据房间号查询居民
     * @param buildingNo 楼栋号
     * @param unitNo 单元号
     * @param roomNo 房间号
     * @return 居民用户对象
     * @throws SQLException SQLException
     */
    @Override
    public User getResidentByRoom(String buildingNo, String unitNo, String roomNo) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userDAO.selectResidentByRoom(conn, buildingNo, unitNo, roomNo);
        } catch (SQLException e) {
            logger.error("根据房间号查询居民失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 根据服务类型查询服务商
     * @param serviceType 服务类型
     * @return 服务商列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> getServiceProvidersByType(String serviceType) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userDAO.selectServiceProvidersByType(conn, serviceType);
        } catch (SQLException e) {
            logger.error("根据服务类型查询服务商失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 验证用户身份
     * @param userId 用户ID
     * @param password 密码
     * @return 验证是否通过
     * @throws SQLException SQLException
     */
    @Override
    public boolean verifyUser(Long userId, String password) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            User user = userDAO.selectById(conn, userId);
            if (user == null) {
                return false;
            }

            String encryptedPassword = encryptPassword(password, user.getSalt());
            return encryptedPassword.equals(user.getPassword());
        } catch (SQLException e) {
            logger.error("验证用户身份失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 更新用户登录信息
     * @param userId 用户ID
     * @param lastLoginIp 最后登录IP
     * @return 更新是否成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean updateLoginInfo(Long userId, String lastLoginIp) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            User user = userDAO.selectById(conn, userId);
            if (user == null) {
                throw new SQLException("用户不存在");
            }

            int result = userDAO.updateLoginInfo(conn, userId, new Date(), lastLoginIp);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("更新登录信息失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return 是否存在
     * @throws SQLException SQLException
     */
    @Override
    public boolean isUsernameExists(String username) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return isUsernameExists(conn, username);
        } catch (SQLException e) {
            logger.error("检查用户名是否存在失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 检查用户名是否已存在（使用指定的数据库连接）
     * @param conn 数据库连接
     * @param username 用户名
     * @return 是否存在
     * @throws SQLException SQLException
     */
    @Override
    public boolean isUsernameExists(Connection conn, String username) throws SQLException {
        try {
            User user = userDAO.selectByUsername(conn, username);
            return user != null;
        } catch (SQLException e) {
            logger.error("检查用户名是否存在失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 检查手机号是否已存在
     * @param phone 手机号
     * @return 是否存在
     * @throws SQLException SQLException
     */
    @Override
    public boolean isPhoneExists(String phone) throws SQLException {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return isPhoneExists(conn, phone);
        } catch (SQLException e) {
            logger.error("检查手机号是否存在失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 检查手机号是否已存在（使用指定的数据库连接）
     * @param conn 数据库连接
     * @param phone 手机号
     * @return 是否存在
     * @throws SQLException SQLException
     */
    @Override
    public boolean isPhoneExists(Connection conn, String phone) throws SQLException {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        try {
            User user = userDAO.selectByPhone(conn, phone);
            return user != null;
        } catch (SQLException e) {
            logger.error("检查手机号是否存在失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 检查邮箱是否已存在
     * @param email 邮箱
     * @return 是否存在
     * @throws SQLException SQLException
     */




    /**
     * 生成盐值
     * @return 盐值
     */
    private String generateSalt() {
        return RandomStringUtils.randomAlphanumeric(16);
    }

    /**
     * 密码加密
     * @param password 原始密码
     * @param salt 盐值
     * @return 加密后的密码
     */
    private String encryptPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String saltedPassword = password + salt;
            byte[] hash = md.digest(saltedPassword.getBytes("UTF-8"));
            
            // 转换为十六进制字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
            logger.error("密码加密失败: " + e.getMessage(), e);
            throw new RuntimeException("密码加密失败", e);
        }
    }
    
    /**
     * 删除用户
     * @param userId 用户ID
     * @return 删除是否成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean deleteUser(Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);
            
            int result = userDAO.deleteById(conn, userId);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("删除用户失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}