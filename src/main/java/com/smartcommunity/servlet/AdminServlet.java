package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.User;
import com.smartcommunity.service.UserService;
import com.smartcommunity.service.impl.UserServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 物业管理员管理Servlet，处理管理员相关的API请求
 */
@WebServlet(name = "AdminServlet", urlPatterns = "/api/admin/*")
public class AdminServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(AdminServlet.class);
    private UserService userService = new UserServiceImpl();

    /**
     * 处理请求，根据请求路径和方法分发到对应的处理方法
     *
     * @param request  HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException      IOException
     */
    @Override
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        String requestMethod = request.getMethod();

        logger.debug("AdminServlet请求到达: {}", requestURI);

        // 提取方法名
        String methodName = getMethodName(request);
        if (methodName == null) {
            logger.error("未找到对应的处理方法，返回404: {}", requestURI);
            notFound(response, "请求路径不正确");
            return;
        }

        try {
            // 调用方法处理请求
            getClass().getDeclaredMethod(methodName, HttpServletRequest.class, HttpServletResponse.class).invoke(this, request, response);
        } catch (NoSuchMethodException e) {
            logger.error("未找到对应的处理方法: " + methodName, e);
            notFound(response, "请求路径不正确");
        } catch (Exception e) {
            logger.error("处理请求失败: " + methodName, e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 根据请求路径获取对应的方法名
     *
     * @param request HttpServletRequest
     * @return String
     */
    private String getMethodName(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        String requestMethod = request.getMethod();

        logger.debug("AdminServlet路径信息: pathInfo={}, requestMethod={}", pathInfo, requestMethod);

        // 处理住户管理相关请求
        if (pathInfo != null) {
            if (pathInfo.startsWith("/residents")) {
                if (requestMethod.equals("GET")) {
                    return "getResidents";
                } else if (requestMethod.equals("POST")) {
                    return "addResident";
                } else if (requestMethod.equals("PUT")) {
                    return "updateResident";
                } else if (requestMethod.equals("DELETE")) {
                    return "deleteResident";
                }
            } else if (pathInfo.startsWith("/residents/")) {
                if (requestMethod.equals("GET")) {
                    return "getResidentById";
                }
            }
        }

        return null;
    }

    /**
     * 获取住户列表
     * @param request 请求对象
     * @param response 响应对象
     * @throws IOException IOException
     */
    private void getResidents(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取分页参数
            int page = Integer.parseInt(request.getParameter("page") != null ? request.getParameter("page") : "1");
            int pageSize = Integer.parseInt(request.getParameter("pageSize") != null ? request.getParameter("pageSize") : "10");
            String searchKey = request.getParameter("search") != null ? request.getParameter("search") : "";

            logger.debug("获取住户列表请求: page={}, pageSize={}, search={}", page, pageSize, searchKey);

            // 调用服务层方法
            List<User> residents;
            int total;

            if (searchKey.isEmpty()) {
                // 获取所有居民用户
                residents = userService.getAllResidents();
                total = residents.size();
            } else {
                // 搜索居民用户
                residents = userService.searchResidents(searchKey);
                total = residents.size();
            }

            // 分页处理
            int startIndex = (page - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);
            List<User> paginatedResidents = residents.subList(startIndex, endIndex);

            // 构建响应数据
            Map<String, Object> data = new HashMap<>();
            data.put("residents", paginatedResidents);
            data.put("total", total);
            data.put("page", page);
            data.put("pageSize", pageSize);

            logger.debug("获取住户列表成功: 共{}条，当前页{}条", total, paginatedResidents.size());
            success(response, data);
        } catch (SQLException e) {
            logger.error("获取住户列表失败: " + e.getMessage(), e);
            error(response, "获取住户列表失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取住户列表失败: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 根据ID获取住户详情
     * @param request 请求对象
     * @param response 响应对象
     * @throws IOException IOException
     */
    private void getResidentById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String pathInfo = request.getPathInfo();
            String[] pathSegments = pathInfo.split("/");
            if (pathSegments.length < 3) {
                badRequest(response, "缺少住户ID");
                return;
            }

            long residentId = Long.parseLong(pathSegments[2]);
            logger.debug("获取住户详情请求: id={}", residentId);

            User resident = userService.getUserById(residentId);
            if (resident == null || !resident.isResident()) {
                notFound(response, "住户不存在");
                return;
            }

            logger.debug("获取住户详情成功: id={}", residentId);
            success(response, resident);
        } catch (NumberFormatException e) {
            badRequest(response, "无效的住户ID");
        } catch (SQLException e) {
            logger.error("获取住户详情失败: " + e.getMessage(), e);
            error(response, "获取住户详情失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取住户详情失败: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 添加住户
     * @param request 请求对象
     * @param response 响应对象
     * @throws IOException IOException
     */
    private void addResident(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User resident = parseRequestBody(request, User.class);
            logger.debug("添加住户请求: {}", resident);

            // 设置角色为居民
            resident.setRole(User.ROLE_RESIDENT);

            // 调用服务层方法
            userService.register(resident);

            logger.debug("添加住户成功: {}", resident.getUsername());
            success(response, "添加住户成功");
        } catch (SQLException e) {
            logger.error("添加住户失败: " + e.getMessage(), e);
            error(response, "添加住户失败，请稍后重试");
        } catch (Exception e) {
            logger.error("添加住户失败: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 更新住户信息
     * @param request 请求对象
     * @param response 响应对象
     * @throws IOException IOException
     */
    private void updateResident(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String pathInfo = request.getPathInfo();
            String[] pathSegments = pathInfo.split("/");
            if (pathSegments.length < 3) {
                badRequest(response, "缺少住户ID");
                return;
            }

            long residentId = Long.parseLong(pathSegments[2]);
            User resident = parseRequestBody(request, User.class);
            resident.setId(residentId);

            logger.debug("更新住户请求: id={}, 数据={}", residentId, resident);

            // 调用服务层方法
            userService.updateUser(resident);

            logger.debug("更新住户成功: id={}", residentId);
            success(response, "更新住户成功");
        } catch (NumberFormatException e) {
            badRequest(response, "无效的住户ID");
        } catch (SQLException e) {
            logger.error("更新住户失败: " + e.getMessage(), e);
            error(response, "更新住户失败，请稍后重试");
        } catch (Exception e) {
            logger.error("更新住户失败: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 删除住户
     * @param request 请求对象
     * @param response 响应对象
     * @throws IOException IOException
     */
    private void deleteResident(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String pathInfo = request.getPathInfo();
            String[] pathSegments = pathInfo.split("/");
            if (pathSegments.length < 3) {
                badRequest(response, "缺少住户ID");
                return;
            }

            long residentId = Long.parseLong(pathSegments[2]);
            logger.debug("删除住户请求: id={}", residentId);

            // 调用服务层方法
            userService.deleteUser(residentId);

            logger.debug("删除住户成功: id={}", residentId);
            success(response, "删除住户成功");
        } catch (NumberFormatException e) {
            badRequest(response, "无效的住户ID");
        } catch (SQLException e) {
            logger.error("删除住户失败: " + e.getMessage(), e);
            error(response, "删除住户失败，请稍后重试");
        } catch (Exception e) {
            logger.error("删除住户失败: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }
}