package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.UserProperty;
import com.smartcommunity.service.UserPropertyService;
import com.smartcommunity.service.impl.UserPropertyServiceImpl;
import com.smartcommunity.dao.impl.UserPropertyDAOImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 物业费模块的Servlet，提供RESTful API接口
 */
// 使用注解配置Servlet映射
@WebServlet(name = "UserPropertyServlet", urlPatterns = "/api/property-fees/*")
public class UserPropertyServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(UserPropertyServlet.class);
    private UserPropertyService userPropertyService = new UserPropertyServiceImpl(new UserPropertyDAOImpl());

    /**
     * 获取用户未缴物业费列表
     * GET /api/property-fees
     */
    private void getUnpaidProperties(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            
            List<UserProperty> unpaidProperties = userPropertyService.getUnpaidPropertiesByUserId(userId);
            success(response, unpaidProperties);
        } catch (SQLException e) {
            logger.error("获取未缴物业费列表失败: " + e.getMessage(), e);
            error(response, "获取未缴物业费列表失败");
        }
    }

    /**
     * 获取物业费记录详情
     * GET /api/property-fees/{id}
     */
    private void getPropertyById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long propertyId = getIdFromPath(request);
            Long userId = getCurrentUserId(request);
            if (propertyId == null || userId == null) {
                badRequest(response, "无效的物业费ID或用户ID");
                return;
            }
            
            UserProperty property = userPropertyService.getPropertyById(propertyId);
            if (property == null) {
                notFound(response, "物业费记录不存在");
                return;
            }
            
            // 验证用户权限
            if (property.getUserId() == null || !property.getUserId().equals(userId)) {
                forbidden(response, "无权访问该物业费记录");
                return;
            }
            
            success(response, property);
        } catch (SQLException e) {
            logger.error("获取物业费记录详情失败: " + e.getMessage(), e);
            error(response, "获取物业费记录详情失败");
        }
    }

    /**
     * 获取用户缴费记录列表
     * GET /api/property-fees/records
     */
    private void getPropertyRecords(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            
            Integer status = request.getParameter("status") != null ? Integer.parseInt(request.getParameter("status")) : null;
            Integer pageNum = request.getParameter("pageNum") != null ? Integer.parseInt(request.getParameter("pageNum")) : 1;
            Integer pageSize = request.getParameter("pageSize") != null ? Integer.parseInt(request.getParameter("pageSize")) : 10;
            
            List<UserProperty> records = userPropertyService.getPropertiesByUserId(userId, status, pageSize, (pageNum - 1) * pageSize);
            long total = userPropertyService.countPropertiesByUserId(userId, status);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", records);
            result.put("total", total);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            
            success(response, result);
        } catch (SQLException e) {
            logger.error("获取缴费记录列表失败: " + e.getMessage(), e);
            error(response, "获取缴费记录列表失败");
        }
    }

    /**
     * 缴纳物业费
     * POST /api/property-fees/pay
     */
    private void payPropertyFee(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            // 测试环境下允许未登录用户进行支付
            // if (userId == null) {
            //     unauthorized(response, "用户未登录");
            //     return;
            // }
            
            Map<String, Object> requestBody = parseRequestBody(request, Map.class);
            // 同时支持id和propertyId参数名，提高兼容性
            Object idObj = requestBody.get("propertyId");
            if (idObj == null) {
                idObj = requestBody.get("id");
            }
            if (idObj == null) {
                badRequest(response, "缺少必要参数id");
                return;
            }
            
            // 处理字符串和数字类型的id参数
            Long propertyId;
            if (idObj instanceof String) {
                try {
                    propertyId = Long.parseLong((String) idObj);
                } catch (NumberFormatException e) {
                    badRequest(response, "无效的物业费ID格式");
                    return;
                }
            } else if (idObj instanceof Number) {
                propertyId = ((Number) idObj).longValue();
            } else {
                badRequest(response, "无效的物业费ID类型");
                return;
            }
            
            boolean success = userPropertyService.payPropertyFee(propertyId, userId);
            if (success) {
                success(response, "物业费缴纳成功");
            } else {
                badRequest(response, "物业费缴纳失败");
            }
        } catch (SQLException e) {
            logger.error("缴纳物业费失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("缴纳物业费异常: " + e.getMessage(), e);
            error(response, "物业费缴纳失败，请稍后重试");
        }
    }
    
    /**
     * 获取单个待缴物业费信息
     * GET /api/property-fee/pending
     */
    private void getPendingProperty(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            
            // 调用service获取待缴物业费列表
            List<UserProperty> unpaidProperties = userPropertyService.getUnpaidPropertiesByUserId(userId);
            
            // 如果有未缴记录，返回第一条
            if (unpaidProperties != null && !unpaidProperties.isEmpty()) {
                UserProperty pendingProperty = unpaidProperties.get(0);
                success(response, pendingProperty);
            } else {
                // 没有未缴记录，返回空数据或默认值
                UserProperty emptyProperty = new UserProperty();
                emptyProperty.setPropertyName("幸福家园物业");
                emptyProperty.setAmount(0.0);
                emptyProperty.setPaymentCycle(UserProperty.CYCLE_MONTHLY);
                emptyProperty.setDueDate(new java.util.Date());
                success(response, emptyProperty);
            }
        } catch (SQLException e) {
            logger.error("获取待缴物业费信息失败: " + e.getMessage(), e);
            error(response, "获取待缴物业费信息失败");
        }
    }


}