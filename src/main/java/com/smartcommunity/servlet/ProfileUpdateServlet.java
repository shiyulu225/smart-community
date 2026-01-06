package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.User;
import com.smartcommunity.service.UserService;
import com.smartcommunity.service.impl.UserServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 个人资料修改Servlet
 * 处理用户昵称和手机号的修改请求
 */
@WebServlet(name = "ProfileUpdateServlet", urlPatterns = {"/api/users/profile"})
public class ProfileUpdateServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(ProfileUpdateServlet.class);
    private UserService userService = new UserServiceImpl();



    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取当前登录用户ID
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            // 查询当前用户信息
            User currentUser = userService.getUserById(userId);
            if (currentUser == null) {
                notFound(response, "用户不存在");
                return;
            }
            
            // 打印调试信息
            logger.info("当前用户信息: ");
            logger.info("ID: {}", currentUser.getId());
            logger.info("Username: {}", currentUser.getUsername());
            logger.info("RealName: {}", currentUser.getRealName());
            logger.info("RealName is null: {}", (currentUser.getRealName() == null));
            logger.info("Phone: {}", currentUser.getPhone());
            logger.info("Role: {}", currentUser.getRole());

            // 直接获取请求参数
            Map<String, String> formData = getRequestParams(request);

            // 创建一个新的User对象，并复制currentUser的所有字段
            User updatedUser = new User();
            updatedUser.setId(currentUser.getId());
            updatedUser.setUsername(currentUser.getUsername());
            updatedUser.setPassword(currentUser.getPassword());
            updatedUser.setSalt(currentUser.getSalt());
            updatedUser.setRealName(currentUser.getRealName());
            updatedUser.setPhone(currentUser.getPhone());
            updatedUser.setRole(currentUser.getRole());
            updatedUser.setIdCard(currentUser.getIdCard());
            updatedUser.setAuthStatus(currentUser.getAuthStatus());
            updatedUser.setAuthTime(currentUser.getAuthTime());
            updatedUser.setAuthRemark(currentUser.getAuthRemark());
            updatedUser.setBuildingNo(currentUser.getBuildingNo());
            updatedUser.setUnitNo(currentUser.getUnitNo());
            updatedUser.setRoomNo(currentUser.getRoomNo());
            updatedUser.setHouseholdType(currentUser.getHouseholdType());
            updatedUser.setFamilyMembers(currentUser.getFamilyMembers());
            updatedUser.setDepartment(currentUser.getDepartment());
            updatedUser.setPosition(currentUser.getPosition());
            updatedUser.setPropertyId(currentUser.getPropertyId());
            updatedUser.setPropertyName(currentUser.getPropertyName());
            updatedUser.setCompanyName(currentUser.getCompanyName());
            updatedUser.setBusinessLicense(currentUser.getBusinessLicense());
            updatedUser.setServiceType(currentUser.getServiceType());
            updatedUser.setServiceScope(currentUser.getServiceScope());
            updatedUser.setContactPerson(currentUser.getContactPerson());
            updatedUser.setContactPhone(currentUser.getContactPhone());
            updatedUser.setAddress(currentUser.getAddress());
            updatedUser.setRating(currentUser.getRating());
            updatedUser.setStatus(currentUser.getStatus());
            updatedUser.setLastLoginTime(currentUser.getLastLoginTime());
            updatedUser.setLastLoginIp(currentUser.getLastLoginIp());
            updatedUser.setLoginCount(currentUser.getLoginCount());
            updatedUser.setCreateTime(currentUser.getCreateTime());
            updatedUser.setUpdateTime(currentUser.getUpdateTime());
            updatedUser.setCreatorId(currentUser.getCreatorId());
            updatedUser.setUpdaterId(currentUser.getUpdaterId());
            updatedUser.setDeleted(currentUser.getDeleted());
            updatedUser.setVersion(currentUser.getVersion());

            // 设置昵称
            String nickname = formData.get("nickname");
            if (nickname != null && !nickname.trim().isEmpty()) {
                updatedUser.setUsername(nickname.trim());
            }

            // 设置手机号
            String phone = formData.get("phone");
            if (phone != null && !phone.trim().isEmpty()) {
                updatedUser.setPhone(phone.trim());
            }



            // 打印调试信息
            logger.info("开始更新用户信息，userId: {}", userId);
            logger.info("当前用户版本号: {}", currentUser.getVersion());
            logger.info("更新用户对象版本号: {}", updatedUser.getVersion());
            
            // 更新用户信息
            boolean success = userService.updateUser(updatedUser);
            logger.info("更新操作结果: {}", success);

            if (success) {
                success(response, ApiResponse.success("个人资料更新成功"));
            } else {
                // 打印失败原因分析
                logger.error("个人资料更新失败，可能的原因：");
                logger.error("1. 版本号不匹配，当前用户版本: {}, 更新用户版本: {}", currentUser.getVersion(), updatedUser.getVersion());
                
                // 尝试获取最新版本号
                try {
                    User latestUser = userService.getUserById(userId);
                    logger.error("2. 数据库中的最新版本号: {}", latestUser != null ? latestUser.getVersion() : "未知");
                } catch (SQLException e) {
                    logger.error("获取最新用户信息失败: {}", e.getMessage());
                }
                

                error(response, "个人资料更新失败");
            }

        } catch (SQLException e) {
            logger.error("更新个人资料失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("更新个人资料异常: " + e.getMessage(), e);
            error(response, "更新个人资料失败，请稍后重试");
        }
    }



    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取当前登录用户ID
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            // 查询当前用户信息
            User currentUser = userService.getUserById(userId);
            if (currentUser == null) {
                notFound(response, "用户不存在");
                return;
            }

            // 返回用户信息
            success(response, ApiResponse.success(currentUser));
        } catch (SQLException e) {
            logger.error("获取用户信息失败: " + e.getMessage(), e);
            error(response, "获取用户信息失败");
        }
    }
}
