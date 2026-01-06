package com.smartcommunity.servlet;

import com.smartcommunity.model.SecondHand;
import com.smartcommunity.service.SecondHandService;
import com.smartcommunity.service.impl.SecondHandServiceImpl;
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
 * 二手市场Servlet
 * 处理二手市场相关的HTTP请求
 */
@WebServlet("/api/second-hand/*")
public class SecondHandServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(SecondHandServlet.class);
    private SecondHandService secondHandService = new SecondHandServiceImpl();

    /**
     * 发布二手物品
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void publishItem(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 解析请求体
            SecondHand item = parseRequestBody(request, SecondHand.class);
            
            // 设置发布者ID
            Long userId = getCurrentUserId(request);
            item.setUserId(userId);

            // 发布物品
            Long itemId = secondHandService.publishItem(item);
            
            // 返回成功响应
            success(response, itemId);
        } catch (SQLException e) {
            logger.error("发布二手物品失败", e);
            error(response, "发布二手物品失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 更新二手物品
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void updateItem(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取物品ID
            Long itemId = getIdFromPath(request);
            if (itemId == null) {
                badRequest(response, "物品ID不能为空");
                return;
            }

            // 解析请求体
            SecondHand item = parseRequestBody(request, SecondHand.class);
            item.setId(itemId);
            
            // 设置当前用户ID
            Long userId = getCurrentUserId(request);
            item.setUserId(userId);

            // 更新物品
            boolean updated = secondHandService.updateItem(item);
            if (updated) {
                success(response);
            } else {
                forbidden(response, "没有权限更新该物品");
            }
        } catch (SQLException e) {
            logger.error("更新二手物品失败", e);
            error(response, "更新二手物品失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 删除二手物品
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void deleteItem(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取物品ID
            Long itemId = getIdFromPath(request);
            if (itemId == null) {
                badRequest(response, "物品ID不能为空");
                return;
            }

            // 获取当前用户ID
            Long userId = getCurrentUserId(request);

            // 删除物品
            boolean deleted = secondHandService.deleteItem(itemId, userId);
            if (deleted) {
                success(response);
            } else {
                forbidden(response, "没有权限删除该物品");
            }
        } catch (SQLException e) {
            logger.error("删除二手物品失败", e);
            error(response, "删除二手物品失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 根据ID获取二手物品详情
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void getItemById(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取物品ID
            Long itemId = getIdFromPath(request);
            if (itemId == null) {
                badRequest(response, "物品ID不能为空");
                return;
            }

            // 获取物品详情
            SecondHand item = secondHandService.getItemById(itemId);
            if (item != null) {
                success(response, item);
            } else {
                notFound(response, "物品不存在");
            }
        } catch (SQLException e) {
            logger.error("获取物品详情失败", e);
            error(response, "获取物品详情失败");
        }
    }

    /**
     * 根据条件查询二手物品列表
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void getItemsByCondition(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取请求参数
            Map<String, String> params = getRequestParams(request);

            // 解析查询参数
            String category = params.get("category");
            Double minPrice = params.containsKey("minPrice") ? Double.parseDouble(params.get("minPrice")) : null;
            Double maxPrice = params.containsKey("maxPrice") ? Double.parseDouble(params.get("maxPrice")) : null;
            Integer status = params.containsKey("status") ? Integer.parseInt(params.get("status")) : null;
            int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum")) : 1;
            int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize")) : 10;

            // 查询物品列表
            success(response, secondHandService.getItemsByCondition(category, minPrice, maxPrice, status, pageNum, pageSize));
        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("查询物品列表失败", e);
            error(response, "查询物品列表失败");
        }
    }

    /**
     * 更新二手物品状态
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void updateItemStatus(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取物品ID
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.split("/").length < 3) {
                badRequest(response, "物品ID不能为空");
                return;
            }
            Long itemId = Long.parseLong(pathInfo.split("/")[1]);

            // 解析请求体
            Map<String, Object> requestBody = parseRequestBody(request, Map.class);
            Integer status = (Integer) requestBody.get("status");
            if (status == null || (status != SecondHand.STATUS_AVAILABLE && status != SecondHand.STATUS_SOLD)) {
                badRequest(response, "状态参数错误");
                return;
            }

            // 获取当前用户ID
            Long userId = getCurrentUserId(request);

            // 更新状态
            boolean updated = secondHandService.updateItemStatus(itemId, userId, status);
            if (updated) {
                success(response);
            } else {
                forbidden(response, "没有权限更新该物品状态");
            }
        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("更新物品状态失败", e);
            error(response, "更新物品状态失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }
}