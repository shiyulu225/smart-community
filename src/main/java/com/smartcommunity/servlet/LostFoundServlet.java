package com.smartcommunity.servlet;

import com.smartcommunity.model.LostFound;
import com.smartcommunity.service.LostFoundService;
import com.smartcommunity.service.impl.LostFoundServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * 失物招领Servlet
 * 处理失物招领相关的HTTP请求
 */
@WebServlet(name = "LostFoundServlet", urlPatterns = {"/api/lost-found", "/api/lost-found/*"})
public class LostFoundServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(LostFoundServlet.class);
    private LostFoundService lostFoundService = new LostFoundServiceImpl();

    /**
     * 发布失物招领
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void publishLostFound(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 解析请求体
            LostFound lostFound = parseRequestBody(request, LostFound.class);
            
            // 设置发布者ID
            Long userId = getCurrentUserId(request);
            lostFound.setUserId(userId);

            // 发布失物招领
            Long lostFoundId = lostFoundService.publishLostFound(lostFound);
            
            // 返回成功响应
            success(response, lostFoundId);
        } catch (SQLException e) {
            logger.error("发布失物招领失败", e);
            error(response, "发布失物招领失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 更新失物招领
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void updateLostFound(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取失物招领ID
            Long lostFoundId = getIdFromPath(request);
            if (lostFoundId == null) {
                badRequest(response, "失物招领ID不能为空");
                return;
            }

            // 解析请求体
            LostFound lostFound = parseRequestBody(request, LostFound.class);
            lostFound.setId(lostFoundId);
            
            // 设置当前用户ID
            Long userId = getCurrentUserId(request);
            lostFound.setUserId(userId);

            // 更新失物招领
            boolean updated = lostFoundService.updateLostFound(lostFound);
            if (updated) {
                success(response);
            } else {
                forbidden(response, "没有权限更新该失物招领");
            }
        } catch (SQLException e) {
            logger.error("更新失物招领失败", e);
            error(response, "更新失物招领失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 删除失物招领
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void deleteLostFound(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取失物招领ID
            Long lostFoundId = getIdFromPath(request);
            if (lostFoundId == null) {
                badRequest(response, "失物招领ID不能为空");
                return;
            }

            // 获取当前用户ID
            Long userId = getCurrentUserId(request);

            // 删除失物招领
            boolean deleted = lostFoundService.deleteLostFound(lostFoundId, userId);
            if (deleted) {
                success(response);
            } else {
                forbidden(response, "没有权限删除该失物招领");
            }
        } catch (SQLException e) {
            logger.error("删除失物招领失败", e);
            error(response, "删除失物招领失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 获取所有失物招领列表
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void getLostFounds(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取所有失物招领
            success(response, lostFoundService.getAllLostFounds());
        } catch (SQLException e) {
            logger.error("获取失物招领列表失败", e);
            error(response, "获取失物招领列表失败");
        }
    }

    /**
     * 根据ID获取失物招领详情
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void getLostFoundById(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取失物招领ID
            Long lostFoundId = getIdFromPath(request);
            if (lostFoundId == null) {
                badRequest(response, "失物招领ID不能为空");
                return;
            }

            // 获取失物招领详情
            LostFound lostFound = lostFoundService.getLostFoundById(lostFoundId);
            if (lostFound != null) {
                success(response, lostFound);
            } else {
                notFound(response, "失物招领不存在");
            }
        } catch (SQLException e) {
            logger.error("获取失物招领详情失败", e);
            error(response, "获取失物招领详情失败");
        }
    }

    /**
     * 根据用户ID获取失物招领列表
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void getLostFoundsByUserId(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取用户ID
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.split("/").length < 3) {
                badRequest(response, "用户ID不能为空");
                return;
            }
            Long userId = Long.parseLong(pathInfo.split("/")[2]);

            // 查询失物招领列表
            success(response, lostFoundService.getLostFoundsByUserId(userId));
        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("查询失物招领列表失败", e);
            error(response, "查询失物招领列表失败");
        }
    }

    /**
     * 根据状态获取失物招领列表
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void getLostFoundsByStatus(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取请求参数
            Map<String, String> params = getRequestParams(request);
            String statusStr = params.get("status");
            if (statusStr == null || statusStr.isEmpty()) {
                badRequest(response, "状态参数不能为空");
                return;
            }
            int status = Integer.parseInt(statusStr);

            // 查询失物招领列表
            success(response, lostFoundService.getLostFoundsByStatus(status));
        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("查询失物招领列表失败", e);
            error(response, "查询失物招领列表失败");
        }
    }

    /**
     * 搜索失物招领
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void searchLostFounds(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取请求参数
            Map<String, String> params = getRequestParams(request);
            String keyword = params.getOrDefault("keyword", "");

            // 搜索失物招领
            success(response, lostFoundService.searchLostFounds(keyword));
        } catch (SQLException e) {
            logger.error("搜索失物招领失败", e);
            error(response, "搜索失物招领失败");
        }
    }

    /**
     * 更新失物招领状态
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void updateStatus(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取失物招领ID
            Long lostFoundId = getIdFromPath(request);
            if (lostFoundId == null) {
                badRequest(response, "失物招领ID不能为空");
                return;
            }

            // 解析请求体
            Map<String, Object> requestBody = parseRequestBody(request, Map.class);
            Integer status = (Integer) requestBody.get("status");
            if (status == null) {
                badRequest(response, "状态参数错误");
                return;
            }

            // 获取当前用户ID
            Long userId = getCurrentUserId(request);

            // 更新状态
            boolean updated = lostFoundService.updateStatus(lostFoundId, userId, status);
            if (updated) {
                success(response);
            } else {
                forbidden(response, "没有权限更新该失物招领状态");
            }
        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("更新失物招领状态失败", e);
            error(response, "更新失物招领状态失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 认领失物
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void claimLostItem(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取失物招领ID
            Long lostFoundId = getIdFromPath(request);
            if (lostFoundId == null) {
                badRequest(response, "失物招领ID不能为空");
                return;
            }

            // 获取当前用户ID
            Long userId = getCurrentUserId(request);

            // 认领失物
            boolean claimed = lostFoundService.claimLostItem(lostFoundId, userId);
            if (claimed) {
                success(response);
            } else {
                badRequest(response, "认领失败，此失物可能已被认领");
            }
        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("认领失物失败", e);
            error(response, "认领失物失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }


}