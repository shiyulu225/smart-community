package com.smartcommunity.servlet;

import com.smartcommunity.model.SkillExchange;
import com.smartcommunity.service.SkillExchangeService;
import com.smartcommunity.service.impl.SkillExchangeServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.Map;

/**
 * 技能交换Servlet
 * 处理技能交换相关的HTTP请求
 */
@WebServlet("/api/skill-exchanges/*")
public class SkillExchangeServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(SkillExchangeServlet.class);
    private SkillExchangeService skillExchangeService = new SkillExchangeServiceImpl();

    /**
     * 发布技能交换
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void publishSkillExchange(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 解析请求体
            SkillExchange skillExchange = parseRequestBody(request, SkillExchange.class);
            
            // 设置发布者ID
            Long userId = getCurrentUserId(request);
            skillExchange.setUserId(userId);

            // 发布技能交换
            Long exchangeId = skillExchangeService.publishSkillExchange(skillExchange);
            
            // 返回成功响应
            success(response, exchangeId);
        } catch (SQLException e) {
            logger.error("发布技能交换失败", e);
            error(response, "发布技能交换失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 更新技能交换
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void updateSkillExchange(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取技能交换ID
            Long exchangeId = getIdFromPath(request);
            if (exchangeId == null) {
                badRequest(response, "技能交换ID不能为空");
                return;
            }

            // 解析请求体
            SkillExchange skillExchange = parseRequestBody(request, SkillExchange.class);
            skillExchange.setId(exchangeId);
            
            // 设置当前用户ID
            Long userId = getCurrentUserId(request);
            skillExchange.setUserId(userId);

            // 更新技能交换
            boolean updated = skillExchangeService.updateSkillExchange(skillExchange);
            if (updated) {
                success(response);
            } else {
                forbidden(response, "没有权限更新该技能交换");
            }
        } catch (SQLException e) {
            logger.error("更新技能交换失败", e);
            error(response, "更新技能交换失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 删除技能交换
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void deleteSkillExchange(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取技能交换ID
            Long exchangeId = getIdFromPath(request);
            if (exchangeId == null) {
                badRequest(response, "技能交换ID不能为空");
                return;
            }

            // 获取当前用户ID
            Long userId = getCurrentUserId(request);

            // 删除技能交换
            boolean deleted = skillExchangeService.deleteSkillExchange(exchangeId, userId);
            if (deleted) {
                success(response);
            } else {
                forbidden(response, "没有权限删除该技能交换");
            }
        } catch (SQLException e) {
            logger.error("删除技能交换失败", e);
            error(response, "删除技能交换失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 根据ID获取技能交换详情
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void getSkillExchangeById(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取技能交换ID
            Long exchangeId = getIdFromPath(request);
            if (exchangeId == null) {
                badRequest(response, "技能交换ID不能为空");
                return;
            }

            // 获取技能交换详情
            SkillExchange skillExchange = skillExchangeService.getSkillExchangeById(exchangeId);
            if (skillExchange != null) {
                success(response, skillExchange);
            } else {
                notFound(response, "技能交换不存在");
            }
        } catch (SQLException e) {
            logger.error("获取技能交换详情失败", e);
            error(response, "获取技能交换详情失败");
        }
    }

    /**
     * 根据用户ID获取技能交换列表
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void getSkillExchangesByUserId(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取用户ID
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.split("/").length < 3) {
                badRequest(response, "用户ID不能为空");
                return;
            }
            Long userId = Long.parseLong(pathInfo.split("/")[2]);

            // 查询技能交换列表
            success(response, skillExchangeService.getSkillExchangesByUserId(userId));
        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("查询技能交换列表失败", e);
            error(response, "查询技能交换列表失败");
        }
    }

    /**
     * 根据技能类型获取技能交换列表
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void getSkillExchangesByType(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取请求参数
            Map<String, String> params = getRequestParams(request);
            String skillType = params.get("skillType");
            if (skillType == null || skillType.isEmpty()) {
                badRequest(response, "技能类型不能为空");
                return;
            }

            // 查询技能交换列表
            success(response, skillExchangeService.getSkillExchangesByType(skillType));
        } catch (SQLException e) {
            logger.error("查询技能交换列表失败", e);
            error(response, "查询技能交换列表失败");
        }
    }

    /**
     * 搜索技能交换
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void searchSkillExchanges(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取请求参数
            Map<String, String> params = getRequestParams(request);
            String keyword = params.getOrDefault("keyword", "");

            // 搜索技能交换
            success(response, skillExchangeService.searchSkillExchanges(keyword));
        } catch (SQLException e) {
            logger.error("搜索技能交换失败", e);
            error(response, "搜索技能交换失败");
        }
    }

    /**
     * 更新技能交换状态
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void updateStatus(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取技能交换ID
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.split("/").length < 3) {
                badRequest(response, "技能交换ID不能为空");
                return;
            }
            Long exchangeId = Long.parseLong(pathInfo.split("/")[1]);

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
            boolean updated = skillExchangeService.updateStatus(exchangeId, userId, status);
            if (updated) {
                success(response);
            } else {
                forbidden(response, "没有权限更新该技能交换状态");
            }
        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("更新技能交换状态失败", e);
            error(response, "更新技能交换状态失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }

    /**
     * 完成技能交换
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    private void completeExchange(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 获取技能交换ID
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.split("/").length < 3) {
                badRequest(response, "技能交换ID不能为空");
                return;
            }
            Long exchangeId = Long.parseLong(pathInfo.split("/")[1]);

            // 解析请求体
            Map<String, Object> requestBody = parseRequestBody(request, Map.class);
            Long exchangedWith = Long.parseLong(requestBody.get("exchangedWith").toString());
            if (exchangedWith == null) {
                badRequest(response, "交换对象ID不能为空");
                return;
            }

            // 获取当前用户ID
            Long userId = getCurrentUserId(request);

            // 完成技能交换
            boolean completed = skillExchangeService.completeExchange(exchangeId, userId, exchangedWith, new Date());
            if (completed) {
                success(response);
            } else {
                forbidden(response, "没有权限完成该技能交换");
            }
        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("完成技能交换失败", e);
            error(response, "完成技能交换失败");
        } catch (Exception e) {
            logger.error("解析请求失败", e);
            badRequest(response, "请求参数格式错误");
        }
    }
}
