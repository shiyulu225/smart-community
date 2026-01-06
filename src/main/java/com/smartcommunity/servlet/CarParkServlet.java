package com.smartcommunity.servlet;

import com.smartcommunity.model.CarPark;
import com.smartcommunity.service.CarParkService;
import com.smartcommunity.service.impl.CarParkServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * 停车位模块的Servlet，提供RESTful API接口
 */
@WebServlet(name = "CarParkServlet", urlPatterns = "/api/carparks/*")
public class CarParkServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(CarParkServlet.class);
    private CarParkService carParkService = new CarParkServiceImpl();

    /**
     * 获取所有停车位
     * GET /api/carparks
     */
    private void getAllCarParks(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<CarPark> carParks = carParkService.getAllCarParks();
            success(response, carParks);
        } catch (SQLException e) {
            logger.error("获取所有停车位失败: " + e.getMessage(), e);
            error(response, "获取所有停车位失败，请稍后重试");
        }
    }

    /**
     * 根据ID获取停车位
     * GET /api/carparks/{id}
     */
    private void getCarParkById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = getIdFromPath(request);
            if (id == null) {
                badRequest(response, "无效的停车位ID");
                return;
            }

            CarPark carPark = carParkService.getCarParkById(id);
            if (carPark == null) {
                notFound(response, "停车位不存在");
                return;
            }

            success(response, carPark);
        } catch (SQLException e) {
            logger.error("获取停车位详情失败: " + e.getMessage(), e);
            error(response, "获取停车位详情失败，请稍后重试");
        }
    }

    /**
     * 获取可用停车位
     * GET /api/carparks/available
     */
    private void getAvailableCarParks(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<CarPark> availableCarParks = carParkService.getAvailableCarParks();
            success(response, availableCarParks);
        } catch (SQLException e) {
            logger.error("获取可用停车位失败: " + e.getMessage(), e);
            error(response, "获取可用停车位失败，请稍后重试");
        }
    }

    /**
     * 创建停车位
     * POST /api/carparks
     */
    private void createCarPark(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取当前用户ID
            Long currentUserId = getCurrentUserId(request);
            if (currentUserId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            // 解析请求体
            CarPark carPark = parseRequestBody(request, CarPark.class);
            if (carPark == null) {
                badRequest(response, "请求参数无效");
                return;
            }

            // 验证参数
            if (carPark.getNumber() == null || carPark.getNumber().isEmpty()) {
                badRequest(response, "停车位编号不能为空");
                return;
            }

            // 检查停车位编号是否已存在
            if (carParkService.isNumberExists(carPark.getNumber())) {
                badRequest(response, "停车位编号已存在");
                return;
            }

            // 设置创建者和更新者ID
            carPark.setCreatorId(currentUserId);
            carPark.setUpdaterId(currentUserId);

            // 调用服务创建停车位
            boolean success = carParkService.addCarPark(carPark);
            if (success) {
                this.success(response, "停车位创建成功");
            } else {
                error(response, "停车位创建失败，请稍后重试");
            }
        } catch (SQLException e) {
            logger.error("创建停车位失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("创建停车位异常: " + e.getMessage(), e);
            error(response, "停车位创建失败，请稍后重试");
        }
    }

    /**
     * 更新停车位
     * PUT /api/carparks/{id}
     */
    private void updateCarPark(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取当前用户ID
            Long currentUserId = getCurrentUserId(request);
            if (currentUserId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            // 获取停车位ID
            Long id = getIdFromPath(request);
            if (id == null) {
                badRequest(response, "无效的停车位ID");
                return;
            }

            // 解析请求体
            CarPark carPark = parseRequestBody(request, CarPark.class);
            if (carPark == null) {
                badRequest(response, "请求参数无效");
                return;
            }

            // 设置ID和更新者ID
            carPark.setId(id);
            carPark.setUpdaterId(currentUserId);

            // 调用服务更新停车位
            boolean success = carParkService.updateCarPark(carPark);
            if (success) {
                this.success(response, "停车位更新成功");
            } else {
                notFound(response, "停车位不存在");
            }
        } catch (SQLException e) {
            logger.error("更新停车位失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("更新停车位异常: " + e.getMessage(), e);
            error(response, "停车位更新失败，请稍后重试");
        }
    }

    /**
     * 删除停车位
     * DELETE /api/carparks/{id}
     */
    private void deleteCarPark(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取停车位ID
            Long id = getIdFromPath(request);
            if (id == null) {
                badRequest(response, "无效的停车位ID");
                return;
            }

            // 调用服务删除停车位
            boolean success = carParkService.deleteCarParkById(id);
            if (success) {
                this.success(response, "停车位删除成功");
            } else {
                notFound(response, "停车位不存在");
            }
        } catch (SQLException e) {
            logger.error("删除停车位失败: " + e.getMessage(), e);
            error(response, "删除停车位失败，请稍后重试");
        }
    }
}