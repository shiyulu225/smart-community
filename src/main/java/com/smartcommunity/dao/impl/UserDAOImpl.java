package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.UserDAO;
import com.smartcommunity.model.User;
import com.smartcommunity.utils.DBUtil;
import com.smartcommunity.utils.AESUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 用户DAO实现类
 */
public class UserDAOImpl extends BaseDAOImpl<User> implements UserDAO {
    private static final Logger logger = LogManager.getLogger(UserDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `user` (username, password, salt, real_name, phone, role, " +
            "id_card, auth_status, auth_time, auth_remark, building_no, unit_no, room_no, household_type, family_members, " +
            "department, position, property_id, property_name, company_name, business_license, service_type, service_scope, " +
            "contact_person, contact_phone, address, rating, status, last_login_time, last_login_ip, login_count, " +
            "create_time, update_time, creator_id, updater_id, deleted, version) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String DELETE_SQL = "DELETE FROM `user` WHERE id = ?";

    private static final String UPDATE_SQL = "UPDATE `user` SET username = ?, password = ?, salt = ?, real_name = ?, phone = ?, " +
            "role = ?, id_card = ?, auth_status = ?, auth_time = ?, auth_remark = ?, building_no = ?, unit_no = ?, " +
            "room_no = ?, household_type = ?, family_members = ?, department = ?, position = ?, property_id = ?, property_name = ?, " +
            "company_name = ?, business_license = ?, service_type = ?, service_scope = ?, contact_person = ?, contact_phone = ?, " +
            "address = ?, rating = ?, status = ?, last_login_time = ?, last_login_ip = ?, login_count = ?, " +
            "update_time = ?, updater_id = ?, version = version + 1 WHERE id = ? AND version = ?";

    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `user` WHERE id = ? AND deleted = 0";

    private static final String SELECT_ALL_SQL = "SELECT * FROM `user` WHERE deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_USERNAME_SQL = "SELECT * FROM `user` WHERE username = ? AND deleted = 0";

    private static final String SELECT_BY_PHONE_SQL = "SELECT * FROM `user` WHERE phone = ? AND deleted = 0";

    private static final String SELECT_BY_ROLE_SQL = "SELECT * FROM `user` WHERE role = ? AND deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_AUTH_STATUS_SQL = "SELECT * FROM `user` WHERE auth_status = ? AND deleted = 0 ORDER BY create_time DESC";

    private static final String UPDATE_LAST_LOGIN_SQL = "UPDATE `user` SET last_login_time = ?, last_login_ip = ?, login_count = login_count + 1 WHERE id = ?";

    /**
     * 插入用户数据
     * @param conn 数据库连接
     * @param user 用户对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, User user) throws SQLException {
        try {
            logger.debug("开始插入用户数据 - username: {}", user.getUsername());
            setBaseEntityProperties(user, true);
            
            // 暂时禁用加密功能，直接使用原始数据
            String encryptedPhone = user.getPhone();
            String encryptedIdCard = user.getIdCard();
            String encryptedContactPhone = user.getContactPhone();
            
            logger.debug("用户数据属性设置完成 - createTime: {}, updateTime: {}, deleted: {}, version: {}", 
                user.getCreateTime(), user.getUpdateTime(), user.getDeleted(), user.getVersion());
            
            logger.debug("执行INSERT SQL语句: {}", INSERT_SQL);
            
            int result = updateWithGeneratedKeys(conn, INSERT_SQL, user,
                    user.getUsername(), user.getPassword(), user.getSalt(), user.getRealName(), encryptedPhone,
                    user.getRole(), encryptedIdCard, user.getAuthStatus(),
                    user.getAuthTime(), user.getAuthRemark(), user.getBuildingNo(), user.getUnitNo(), user.getRoomNo(),
                    user.getHouseholdType(), user.getFamilyMembers(), user.getDepartment(), user.getPosition(),
                    user.getPropertyId(), user.getPropertyName(), user.getCompanyName(), user.getBusinessLicense(),
                    user.getServiceType(), user.getServiceScope(), user.getContactPerson(), encryptedContactPhone,
                    user.getAddress(), user.getRating(), user.getStatus(), user.getLastLoginTime(),
                    user.getLastLoginIp(), user.getLoginCount(), user.getCreateTime(), user.getUpdateTime(),
                    user.getCreatorId(), user.getUpdaterId(), user.getDeleted(), user.getVersion());
            
            logger.debug("INSERT SQL执行结果: {}, 自动生成的主键: {}", result, user.getId());
            return result;
        } catch (SQLException e) {
            logger.error("插入用户数据失败: " + e.getMessage(), e);
            logger.error("SQL异常详情: 错误代码={}, SQL状态={}, 错误信息={}", e.getErrorCode(), e.getSQLState(), e.getMessage());
            throw e;
        }
    }

    /**
     * 根据ID删除用户
     * @param conn 数据库连接
     * @param id 用户ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        try {
            return update(conn, DELETE_SQL, id);
        } catch (SQLException e) {
            logger.error("删除用户数据失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新用户数据
     * @param conn 数据库连接
     * @param user 用户对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, User user) throws SQLException {
        try {
            setBaseEntityProperties(user, false);
            
            // 暂时禁用加密功能，直接使用原始数据
            String encryptedPhone = user.getPhone();
            String encryptedIdCard = user.getIdCard();
            String encryptedContactPhone = user.getContactPhone();
            
            return update(conn, UPDATE_SQL,
                    user.getUsername(), user.getPassword(), user.getSalt(), user.getRealName(), encryptedPhone,
                    user.getRole(), encryptedIdCard, user.getAuthStatus(),
                    user.getAuthTime(), user.getAuthRemark(), user.getBuildingNo(), user.getUnitNo(), user.getRoomNo(),
                    user.getHouseholdType(), user.getFamilyMembers(), user.getDepartment(), user.getPosition(),
                    user.getPropertyId(), user.getPropertyName(), user.getCompanyName(), user.getBusinessLicense(),
                    user.getServiceType(), user.getServiceScope(), user.getContactPerson(), encryptedContactPhone,
                    user.getAddress(), user.getRating(), user.getStatus(), user.getLastLoginTime(),
                    user.getLastLoginIp(), user.getLoginCount(), user.getUpdateTime(), user.getUpdaterId(),
                    user.getId(), user.getVersion());
        } catch (SQLException e) {
            logger.error("更新用户数据失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID查询用户
     * @param conn 数据库连接
     * @param id 用户ID
     * @return 用户对象
     * @throws SQLException SQLException
     */
    @Override
    public User selectById(Connection conn, Long id) throws SQLException {
        try {
            logger.debug("开始根据ID查询用户 - id: {}", id);
            logger.debug("执行SQL: {}, 参数: {}", SELECT_BY_ID_SQL, id);
            
            List<User> users = query(conn, SELECT_BY_ID_SQL, id);
            logger.debug("使用BaseDAOImpl.query查询结果数量: {}", users.size());
            
            for (int i = 0; i < users.size(); i++) {
                User user = users.get(i);
                logger.debug("查询结果第{}个用户: id={}, username={}, role={}", i+1, user.getId(), user.getUsername(), user.getRole());
            }
            
            if (!users.isEmpty()) {
                User user = users.get(0);
                logger.debug("最终返回的用户: id={}, username={}, role={}", user.getId(), user.getUsername(), user.getRole());
                decryptUserSensitiveInfo(user);
                return user;
            }
            logger.debug("未查询到ID为{}的用户", id);
            return null;
        } catch (SQLException e) {
            logger.error("根据ID查询用户失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 查询所有用户
     * @param conn 数据库连接
     * @return 用户列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> selectAll(Connection conn) throws SQLException {
        try {
            List<User> users = query(conn, SELECT_ALL_SQL);
            // 解密敏感信息
            for (User user : users) {
                decryptUserSensitiveInfo(user);
            }
            return users;
        } catch (SQLException e) {
            logger.error("查询所有用户失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据用户名查询用户
     * @param conn 数据库连接
     * @param username 用户名
     * @return 用户对象
     * @throws SQLException SQLException
     */
    @Override
    public User selectByUsername(Connection conn, String username) throws SQLException {
        try {
            // 暂时禁用加密功能，直接使用原始数据查询
            List<User> users = query(conn, SELECT_BY_USERNAME_SQL, username);
            if (!users.isEmpty()) {
                User user = users.get(0);
                // 不需要解密，因为存储的是原始数据
                return user;
            }
            return null;
        } catch (SQLException e) {
            logger.error("根据用户名查询用户失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据手机号查询用户
     * @param conn 数据库连接
     * @param phone 手机号
     * @return 用户对象
     * @throws SQLException SQLException
     */
    @Override
    public User selectByPhone(Connection conn, String phone) throws SQLException {
        try {
            // 暂时禁用加密功能，直接使用原始数据查询
            List<User> users = query(conn, SELECT_BY_PHONE_SQL, phone);
            if (!users.isEmpty()) {
                User user = users.get(0);
                // 不需要解密，因为存储的是原始数据
                return user;
            }
            return null;
        } catch (SQLException e) {
            logger.error("根据手机号查询用户失败: " + e.getMessage(), e);
            throw e;
        }
    }



    /**
     * 根据角色查询用户
     * @param conn 数据库连接
     * @param role 角色
     * @return 用户列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> selectByRole(Connection conn, int role) throws SQLException {
        try {
            List<User> users = query(conn, SELECT_BY_ROLE_SQL, role);
            // 解密敏感信息
            for (User user : users) {
                decryptUserSensitiveInfo(user);
            }
            return users;
        } catch (SQLException e) {
            logger.error("根据角色查询用户失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据认证状态查询用户
     * @param conn 数据库连接
     * @param authStatus 认证状态
     * @return 用户列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> selectByAuthStatus(Connection conn, int authStatus) throws SQLException {
        try {
            List<User> users = query(conn, SELECT_BY_AUTH_STATUS_SQL, authStatus);
            // 解密敏感信息
            for (User user : users) {
                decryptUserSensitiveInfo(user);
            }
            return users;
        } catch (SQLException e) {
            logger.error("根据认证状态查询用户失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新登录信息
     * @param conn 数据库连接
     * @param id 用户ID
     * @param lastLoginTime 最后登录时间
     * @param lastLoginIp 最后登录IP
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateLoginInfo(Connection conn, Long id, Date lastLoginTime, String lastLoginIp) throws SQLException {
        try {
            return update(conn, UPDATE_LAST_LOGIN_SQL, lastLoginTime, lastLoginIp, id);
        } catch (SQLException e) {
            logger.error("更新登录信息失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新用户密码
     * @param conn 数据库连接
     * @param id 用户ID
     * @param password 新密码
     * @param salt 盐值
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updatePassword(Connection conn, Long id, String password, String salt) throws SQLException {
        try {
            String sql = "UPDATE `user` SET password = ?, salt = ?, update_time = ? WHERE id = ? AND deleted = 0";
            return update(conn, sql, password, salt, new java.util.Date(), id);
        } catch (SQLException e) {
            logger.error("更新用户密码失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新用户状态
     * @param conn 数据库连接
     * @param id 用户ID
     * @param status 状态
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateStatus(Connection conn, Long id, int status) throws SQLException {
        try {
            String sql = "UPDATE `user` SET status = ?, update_time = ? WHERE id = ? AND deleted = 0";
            return update(conn, sql, status, new java.util.Date(), id);
        } catch (SQLException e) {
            logger.error("更新用户状态失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新用户实名认证状态
     * @param conn 数据库连接
     * @param id 用户ID
     * @param authStatus 认证状态
     * @param authRemark 认证备注
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateAuthStatus(Connection conn, Long id, int authStatus, String authRemark) throws SQLException {
        try {
            String sql = "UPDATE `user` SET auth_status = ?, auth_remark = ?, auth_time = ?, update_time = ? WHERE id = ? AND deleted = 0";
            return update(conn, sql, authStatus, authRemark, new java.util.Date(), new java.util.Date(), id);
        } catch (SQLException e) {
            logger.error("更新用户认证状态失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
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
    @Override
    public int updateRealNameAuth(Connection conn, Long id, String idCard, String idCardImg, int authStatus) throws SQLException {
        try {
            // 加密身份证号
            String encryptedIdCard = null;
            try {
                if (idCard != null) {
                    encryptedIdCard = AESUtil.encrypt(idCard, AESUtil.getAESKey());
                }
            } catch (Exception e) {
                logger.error("加密用户身份证号失败: " + e.getMessage(), e);
                throw new SQLException("加密用户身份证号失败", e);
            }
            
            String sql = "UPDATE `user` SET id_card = ?, id_card_img = ?, auth_status = ?, auth_time = ?, update_time = ? WHERE id = ? AND deleted = 0";
            return update(conn, sql, encryptedIdCard, idCardImg, authStatus, new java.util.Date(), new java.util.Date(), id);
        } catch (SQLException e) {
            logger.error("更新用户实名认证信息失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据条件查询用户总数
     * @param conn 数据库连接
     * @param role 角色（可选）
     * @param authStatus 认证状态（可选）
     * @param keyword 关键字（用户名、手机号、真实姓名）
     * @return 用户总数
     * @throws SQLException SQLException
     */
    @Override
    public long countByCondition(Connection conn, Integer role, Integer authStatus, String keyword) throws SQLException {
        try {
            StringBuilder sqlBuilder = new StringBuilder("SELECT COUNT(*) FROM `user` WHERE deleted = 0");
            java.util.List<Object> params = new java.util.ArrayList<>();

            // 动态添加条件
            if (role != null) {
                sqlBuilder.append(" AND role = ?");
                params.add(role);
            }
            if (authStatus != null) {
                sqlBuilder.append(" AND auth_status = ?");
                params.add(authStatus);
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                sqlBuilder.append(" AND (username LIKE ? OR phone LIKE ? OR real_name LIKE ?)");
                String likeKeyword = "%" + keyword.trim() + "%";
                params.add(likeKeyword);
                params.add(likeKeyword);
                params.add(likeKeyword);
            }

            // 执行查询
            ResultSet rs = null;
            PreparedStatement ps = null;
            try {
                ps = conn.prepareStatement(sqlBuilder.toString());
                // 设置参数
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getLong(1);
                }
                return 0;
            } finally {
                closeResource(null, ps, rs);
            }
        } catch (SQLException e) {
            logger.error("根据条件查询用户总数失败: " + e.getMessage(), e);
            throw e;
        }
    }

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
    @Override
    public List<User> selectByCondition(Connection conn, Integer role, Integer authStatus, String keyword, int start, int pageSize) throws SQLException {
        try {
            StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM `user` WHERE deleted = 0");
            java.util.List<Object> params = new java.util.ArrayList<>();

            // 动态添加条件
            if (role != null) {
                sqlBuilder.append(" AND role = ?");
                params.add(role);
            }
            if (authStatus != null) {
                sqlBuilder.append(" AND auth_status = ?");
                params.add(authStatus);
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                sqlBuilder.append(" AND (username LIKE ? OR phone LIKE ? OR real_name LIKE ?)");
                String likeKeyword = "%" + keyword.trim() + "%";
                params.add(likeKeyword);
                params.add(likeKeyword);
                params.add(likeKeyword);
            }

            // 添加分页
            sqlBuilder.append(" ORDER BY create_time DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add(start);

            // 执行查询
            List<User> users = query(conn, sqlBuilder.toString(), params.toArray());
            // 解密敏感信息
            for (User user : users) {
                decryptUserSensitiveInfo(user);
            }
            return users;
        } catch (SQLException e) {
            logger.error("根据条件分页查询用户失败: " + e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<User> selectServiceProvidersByType(Connection conn, String serviceType) throws SQLException {
        try {
            String sql = "SELECT * FROM `user` WHERE deleted = 0 AND role = 3 AND service_type LIKE ? AND auth_status = 1 ORDER BY rating DESC";
            List<User> users = query(conn, sql, "%" + serviceType + "%");
            // 解密敏感信息
            for (User user : users) {
                decryptUserSensitiveInfo(user);
            }
            return users;
        } catch (SQLException e) {
            logger.error("根据服务类型查询服务商失败: " + e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<User> selectPropertyAdmins(Connection conn, int propertyId) throws SQLException {
        try {
            String sql = "SELECT * FROM `user` WHERE deleted = 0 AND role = 1 AND property_id = ? ORDER BY create_time DESC";
            List<User> users = query(conn, sql, propertyId);
            // 解密敏感信息
            for (User user : users) {
                decryptUserSensitiveInfo(user);
            }
            return users;
        } catch (SQLException e) {
            logger.error("查询物业所属管理员失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public User selectResidentByRoom(Connection conn, String buildingNo, String unitNo, String roomNo) throws SQLException {
        try {
            String sql = "SELECT * FROM `user` WHERE deleted = 0 AND role = 2 AND building_no = ? AND unit_no = ? AND room_no = ?";
            List<User> users = query(conn, sql, buildingNo, unitNo, roomNo);
            if (!users.isEmpty()) {
                User user = users.get(0);
                decryptUserSensitiveInfo(user);
                return user;
            }
            return null;
        } catch (SQLException e) {
            logger.error("根据房间号查询居民失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * 查询评分最高的服务提供商
     * @param conn 数据库连接
     * @param limit 查询数量
     * @return 服务提供商列表
     * @throws SQLException SQLException
     */
    @Override
    public List<User> getTopRatedServiceProviders(Connection conn, int limit) throws SQLException {
        try {
            String sql = "SELECT * FROM `user` WHERE role = 3 AND auth_status = 2 AND deleted = 0 AND status = 1 ORDER BY rating DESC LIMIT ?";
            List<User> users = query(conn, sql, limit);
            // 解密敏感信息
            for (User user : users) {
                decryptUserSensitiveInfo(user);
            }
            return users;
        } catch (SQLException e) {
            logger.error("查询评分最高的服务提供商失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * 解密用户敏感信息
     * @param user 用户对象
     */
    private void decryptUserSensitiveInfo(User user) {
        if (user == null) {
            return;
        }
        
        try {
            // 注意：当前版本已禁用加密功能，存储的是原始数据，不需要解密
            // 以下解密代码暂时注释，避免解密原始数据导致的异常
            /*
            // 解密手机号
            if (user.getPhone() != null) {
                user.setPhone(AESUtil.decrypt(user.getPhone(), AESUtil.getAESKey()));
            }
            
            // 解密身份证号
            if (user.getIdCard() != null) {
                user.setIdCard(AESUtil.decrypt(user.getIdCard(), AESUtil.getAESKey()));
            }
            
            // 解密联系电话
            if (user.getContactPhone() != null) {
                user.setContactPhone(AESUtil.decrypt(user.getContactPhone(), AESUtil.getAESKey()));
            }
            */
        } catch (Exception e) {
            logger.error("解密用户敏感信息失败: " + e.getMessage(), e);
        }
    }
}