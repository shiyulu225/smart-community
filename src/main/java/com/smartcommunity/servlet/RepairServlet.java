package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.Repair;
import com.smartcommunity.model.User;
import com.smartcommunity.service.RepairService;
import com.smartcommunity.service.impl.RepairServiceImpl;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.smartcommunity.filter.CachedRequestBodyHttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报修模块的Servlet，提供RESTful API接口
 */
@WebServlet(name = "RepairServlet", urlPatterns = {"/api/repairs", "/api/repairs/*"})
public class RepairServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(RepairServlet.class);
    private RepairService repairService = new RepairServiceImpl();
    
    // 报修图片存储根目录
    private static final String UPLOAD_DIR = "repair_images";
    // 最大文件大小 (5MB)
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    // 支持的图片格式
    private static final List<String> SUPPORTED_FORMATS = Arrays.asList("image/jpeg", "image/png");
    // 格式对应的扩展名
    private static final Map<String, String> FORMAT_EXTENSIONS;
    
    static {
        FORMAT_EXTENSIONS = new HashMap<>();
        FORMAT_EXTENSIONS.put("image/jpeg", ".jpg");
        FORMAT_EXTENSIONS.put("image/png", ".png");
    }
    // 最大图片数量
    private static final int MAX_IMAGE_COUNT = 3;

    /**
     * 创建报修记录
     * POST /api/repairs
     */
    private void createRepair(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logger.debug("createRepair方法被调用");
        logger.debug("请求方法: {}", request.getMethod());
        logger.debug("请求URI: {}", request.getRequestURI());
        logger.debug("Content-Type: {}", request.getContentType());
        logger.debug("Content-Length: {}", request.getContentLength());
        
        // 记录请求体
        String requestBody = "";
        if (request instanceof CachedRequestBodyHttpServletRequest) {
            try {
                requestBody = ((CachedRequestBodyHttpServletRequest) request).getRequestBodyAsString();
                logger.debug("请求体: {}", requestBody);
            } catch (IOException e) {
                logger.error("读取请求体失败: {}", e.getMessage());
            }
        }
        
        boolean isMultipart = ServletFileUpload.isMultipartContent(request);
        logger.debug("isMultipart: {}", isMultipart);
        
        List<String> imagePaths = new ArrayList<>();
        List<FileItem> imageFileItems = new ArrayList<>();
        
        try {
            // 获取当前登录用户ID
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            Map<String, String> formData = new HashMap<>();
            logger.debug("创建formData: {}", formData);

            // 解析请求数据
            if (isMultipart) {
                // 配置文件上传
                DiskFileItemFactory factory = new DiskFileItemFactory();
                ServletFileUpload upload = new ServletFileUpload(factory);
                upload.setFileSizeMax(MAX_FILE_SIZE);

                // 获取所有表单字段
                List<FileItem> formItems = upload.parseRequest(request);

                // 解析表单数据
                for (FileItem item : formItems) {
                    if (item.isFormField()) {
                        // 普通表单字段
                        String fieldName = item.getFieldName();
                        String fieldValue = item.getString("UTF-8");
                        logger.debug("表单字段: {} = {}", fieldName, fieldValue);
                        formData.put(fieldName, fieldValue);
                        logger.debug("添加到formData: {} = {}", fieldName, fieldValue);
                    } else {
                        // 文件字段（报修图片）
                        if (item.getSize() > 0) {
                            imageFileItems.add(item);
                        }
                    }
                }
            } else {
                // 非multipart请求
                String contentType = request.getContentType();
                if (contentType != null && contentType.contains("application/json")) {
                    // JSON格式请求，解析请求体
                    logger.debug("检测到JSON请求，contentType: {}", contentType);
                    try {
                        logger.debug("开始解析JSON请求体");
                        // 直接获取缓存的请求体字符串并解析
                        String jsonBody = ((CachedRequestBodyHttpServletRequest) request).getRequestBodyAsString();
                        logger.debug("JSON请求体原始内容: {}", jsonBody);
                        
                        // 使用objectMapper直接解析为Map
                        Map<String, Object> jsonParams = objectMapper.readValue(jsonBody, Map.class);
                        logger.debug("JSON请求体解析成功，内容: {}", jsonParams);
                        
                        // 将Object转换为String
                        for (Map.Entry<String, Object> entry : jsonParams.entrySet()) {
                            String key = entry.getKey();
                            Object value = entry.getValue();
                            logger.debug("JSON参数: {} = {} (类型: {})", key, value, value != null ? value.getClass().getName() : "null");
                            if (value != null) {
                                String stringValue = value.toString();
                                formData.put(key, stringValue);
                                logger.debug("添加到formData: {} = {}", key, stringValue);
                            } else {
                                logger.debug("JSON参数 {} 的值为null，跳过添加到formData", key);
                            }
                        }
                        
                        // JSON兼容处理：将description映射到content
                        if (jsonParams.containsKey("description") && !jsonParams.containsKey("content")) {
                            Object description = jsonParams.get("description");
                            if (description != null) {
                                String contentValue = description.toString();
                                formData.put("content", contentValue);
                                logger.debug("将JSON参数description映射到content: {}", contentValue);
                            }
                        }
                        
                        // JSON兼容处理：将type映射到category
                        if (jsonParams.containsKey("type") && !jsonParams.containsKey("category")) {
                            Object type = jsonParams.get("type");
                            if (type != null) {
                                String categoryValue = type.toString();
                                formData.put("category", categoryValue);
                                logger.debug("将JSON参数type映射到category: {}", categoryValue);
                            }
                        }
                        
                        // 如果没有address参数，提供默认值
                        if (!formData.containsKey("address")) {
                            formData.put("address", "默认地址");
                            logger.debug("未提供address参数，使用默认地址");
                        }
                    } catch (Exception e) {
                        logger.error("解析JSON请求失败: " + e.getMessage(), e);
                        badRequest(response, "请求格式错误");
                        return;
                    }
                } else {
                    // 普通表单请求，直接获取参数
                    Map<String, String> requestParams = getRequestParams(request);
                    logger.debug("普通表单请求参数: {}", requestParams);
                    formData.putAll(requestParams);
                }
            }
            
            // 记录完整的formData内容
            logger.debug("完整的formData内容: {}", formData);
            logger.debug("formData中的category值: {} (类型: {})", formData.get("category"), formData.get("category") != null ? formData.get("category").getClass().getName() : "null");

            // 验证图片数量
            if (imageFileItems.size() > MAX_IMAGE_COUNT) {
                badRequest(response, "最多只能上传3张图片");
                return;
            }

            // 保存图片并获取路径
            for (FileItem imageFileItem : imageFileItems) {
                // 验证文件大小
                if (imageFileItem.getSize() > MAX_FILE_SIZE) {
                    badRequest(response, "每张图片大小不能超过5MB");
                    return;
                }

                // 验证文件格式
                String contentType = imageFileItem.getContentType();
                if (!SUPPORTED_FORMATS.contains(contentType)) {
                    badRequest(response, "图片格式不正确，支持jpg/png格式");
                    return;
                }

                // 保存图片文件
                String imagePath = saveRepairImage(imageFileItem, userId);
                imagePaths.add(imagePath);
            }

            // 创建报修对象
            logger.debug("formData内容: {}", formData);
            logger.debug("category值: {}", formData.get("category"));
            logger.debug("title值: {}", formData.get("title"));
            logger.debug("content值: {}", formData.get("content"));
            logger.debug("address值: {}", formData.get("address"));
            
            // 验证必填参数
            if (formData.get("category") == null || formData.get("category").isEmpty()) {
                logger.error("category参数为空");
                badRequest(response, "报修类别不能为空");
                return;
            }
            if (formData.get("title") == null || formData.get("title").isEmpty()) {
                logger.error("title参数为空");
                badRequest(response, "报修标题不能为空");
                return;
            }
            if (formData.get("content") == null || formData.get("content").isEmpty()) {
                logger.error("content参数为空");
                badRequest(response, "报修内容不能为空");
                return;
            }
            if (formData.get("address") == null || formData.get("address").isEmpty()) {
                logger.error("address参数为空");
                badRequest(response, "报修地址不能为空");
                return;
            }
            
            Repair repair = new Repair();
            repair.setUserId(userId);
            repair.setTitle(formData.get("title"));
            repair.setContent(formData.get("content"));
            repair.setCategory(formData.get("category"));
            logger.debug("Repair对象category值: {}", repair.getCategory());
            repair.setAddress(formData.get("address"));
            repair.setStatus(Repair.STATUS_PENDING); // 初始状态为待受理
            
            // 设置图片路径（多个用逗号分隔）
            if (!imagePaths.isEmpty()) {
                repair.setImages(String.join(",", imagePaths));
            }

            // 调用服务创建报修记录
            Long repairId = repairService.createRepair(repair);

            // 返回成功响应
            writeJson(response, ApiResponse.success("报修创建成功", repairId));

        } catch (org.apache.commons.fileupload.FileUploadBase.FileSizeLimitExceededException e) {
            logger.error("图片大小超过限制: " + e.getMessage(), e);
            badRequest(response, "图片大小不能超过5MB");
        } catch (SQLException e) {
            logger.error("创建报修记录失败: " + e.getMessage(), e);
            // 删除已上传的图片
            deleteUploadedImages(imagePaths);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("创建报修记录异常: " + e.getMessage(), e);
            // 删除已上传的图片
            deleteUploadedImages(imagePaths);
            error(response, "报修创建失败，请稍后重试");
        }
    }

    /**
     * 获取报修记录详情
     * GET /api/repairs/{id}
     */
    private void getRepairById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long repairId = getIdFromPath(request);
            Long userId = getCurrentUserId(request);
            if (repairId == null || userId == null) {
                badRequest(response, "无效的报修ID或用户ID");
                return;
            }
            Repair repair = repairService.getRepairById(repairId, userId);
            if (repair == null) {
                notFound(response, "报修记录不存在或无权访问");
                return;
            }
            success(response, repair);
        } catch (SQLException e) {
            logger.error("获取报修记录详情失败: " + e.getMessage(), e);
            error(response, "获取报修记录详情失败");
        }
    }

    /**
     * 获取指派给当前服务商的报修记录列表
     * GET /api/repairs/assigned
     */
    private void getRepairsByAssignedTo(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            Integer status = request.getParameter("status") != null ? Integer.parseInt(request.getParameter("status")) : null;
            Integer pageNum = request.getParameter("pageNum") != null ? Integer.parseInt(request.getParameter("pageNum")) : 1;
            Integer pageSize = request.getParameter("pageSize") != null ? Integer.parseInt(request.getParameter("pageSize")) : 10;
            List<Repair> repairs = repairService.getRepairsByAssignedTo(userId, status, pageNum, pageSize);
            long count = repairService.countRepairsByAssignedTo(userId, status);
            Map<String, Object> result = new HashMap<>();
            result.put("list", repairs);
            result.put("total", count);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            success(response, result);
        } catch (SQLException e) {
            logger.error("获取指派给服务商的报修记录列表失败: " + e.getMessage(), e);
            error(response, "获取报修记录列表失败");
        }
    }

    /**
     * 获取用户的报修记录列表
     * GET /api/repairs
     */
    private void getRepairsByUserId(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            Integer status = request.getParameter("status") != null ? Integer.parseInt(request.getParameter("status")) : null;
            Integer pageNum = request.getParameter("pageNum") != null ? Integer.parseInt(request.getParameter("pageNum")) : 1;
            Integer pageSize = request.getParameter("pageSize") != null ? Integer.parseInt(request.getParameter("pageSize")) : 10;
            List<Repair> repairs = repairService.getRepairsByUserId(userId, status, pageNum, pageSize);
            long count = repairService.countRepairsByUserId(userId, status);
            Map<String, Object> result = new HashMap<>();
            result.put("list", repairs);
            result.put("total", count);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            success(response, result);
        } catch (SQLException e) {
            logger.error("获取用户报修记录列表失败: " + e.getMessage(), e);
            error(response, "获取报修记录列表失败");
        }
    }

    /**
     * 获取指定状态的报修记录列表
     * GET /api/repairs/status
     */
    private void getRepairsByStatus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            Integer status = request.getParameter("status") != null ? Integer.parseInt(request.getParameter("status")) : null;
            Integer pageNum = request.getParameter("pageNum") != null ? Integer.parseInt(request.getParameter("pageNum")) : 1;
            Integer pageSize = request.getParameter("pageSize") != null ? Integer.parseInt(request.getParameter("pageSize")) : 10;
            List<Repair> repairs = repairService.getRepairsByStatus(status, pageNum, pageSize);
            long count = repairService.countRepairsByStatus(status);
            Map<String, Object> result = new HashMap<>();
            result.put("list", repairs);
            result.put("total", count);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            success(response, result);
        } catch (SQLException e) {
            logger.error("获取指定状态的报修记录列表失败: " + e.getMessage(), e);
            error(response, "获取报修记录列表失败");
        }
    }

    /**
     * 获取所有报修记录列表（管理员用）
     * GET /api/repairs/all
     */
    protected void getAllRepairs(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            // 检查是否为物业管理员权限
            Integer role = (Integer) request.getAttribute("role");
            if (role == null || role != User.ROLE_PROPERTY) {
                forbidden(response, "无权访问所有报修记录");
                return;
            }
            Integer status = request.getParameter("status") != null ? Integer.parseInt(request.getParameter("status")) : null;
            Integer pageNum = request.getParameter("pageNum") != null ? Integer.parseInt(request.getParameter("pageNum")) : 1;
            Integer pageSize = request.getParameter("pageSize") != null ? Integer.parseInt(request.getParameter("pageSize")) : 10;
            List<Repair> repairs = repairService.getAllRepairs(pageNum, pageSize, status);
            long count = repairService.countAllRepairs(status);
            Map<String, Object> result = new HashMap<>();
            result.put("list", repairs);
            result.put("total", count);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            success(response, result);
        } catch (SQLException e) {
            logger.error("获取所有报修记录列表失败: " + e.getMessage(), e);
            error(response, "获取报修记录列表失败");
        }
    }

    /**
     * 指派维修人员
     * PUT /api/repairs/{id}/assign
     */
    private void assignRepairman(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long repairId = getIdFromPath(request);
            Long operatorId = getCurrentUserId(request);
            if (repairId == null || operatorId == null) {
                badRequest(response, "无效的报修ID或操作人ID");
                return;
            }
            Map<String, Object> requestBody = parseRequestBody(request, Map.class);
            Long assignedTo = ((Number) requestBody.get("assignedTo")).longValue();
            boolean success = repairService.assignRepairman(repairId, assignedTo, operatorId);
            if (success) {
                writeJson(response, ApiResponse.success("维修人员指派成功"));
            } else {
                badRequest(response, "维修人员指派失败");
            }
        } catch (SQLException e) {
            logger.error("指派维修人员失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("指派维修人员异常: " + e.getMessage(), e);
            error(response, "维修人员指派失败，请稍后重试");
        }
    }

    /**
     * 更新报修状态
     * PUT /api/repairs/{id}/status
     */
    private void updateRepairStatus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            logger.debug("updateRepairStatus方法被调用，请求URI: {}", request.getRequestURI());
            logger.debug("请求方法: {}", request.getMethod());
            
            // 记录请求头中的Authorization
            String authHeader = request.getHeader("Authorization");
            logger.debug("Authorization头: {}", authHeader);
            
            // 记录请求属性中的用户信息
            logger.debug("请求属性中的userId: {}", request.getAttribute("userId"));
            logger.debug("请求属性中的role: {}", request.getAttribute("role"));
            
            Long repairId = getIdFromPath(request);
            Long operatorId = getCurrentUserId(request);
            
            logger.debug("解析得到的repairId: {}, operatorId: {}", repairId, operatorId);
            
            if (repairId == null || operatorId == null) {
                logger.error("无效的报修ID或操作人ID: repairId={}, operatorId={}", repairId, operatorId);
                badRequest(response, "无效的报修ID或操作人ID");
                return;
            }
            
            // 记录请求体
            String requestBodyStr = "";
            if (request instanceof CachedRequestBodyHttpServletRequest) {
                try {
                    requestBodyStr = ((CachedRequestBodyHttpServletRequest) request).getRequestBodyAsString();
                    logger.debug("请求体: {}", requestBodyStr);
                } catch (IOException e) {
                    logger.error("读取请求体失败: {}", e.getMessage());
                }
            }
            
            Map<String, Object> requestBody = parseRequestBody(request, Map.class);
            logger.debug("解析后的请求体: {}", requestBody);
            
            Integer status = ((Number) requestBody.get("status")).intValue();
            logger.debug("要更新的状态: {}", status);
            
            boolean success = repairService.updateRepairStatus(repairId, status, operatorId);
            logger.debug("维修状态更新结果: {}, repairId: {}, status: {}, operatorId: {}", success, repairId, status, operatorId);
            
            if (success) {
                writeJson(response, ApiResponse.success("报修状态更新成功"));
            } else {
                badRequest(response, "报修状态更新失败");
            }
        } catch (SQLException e) {
            logger.error("更新报修状态失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("更新报修状态异常: " + e.getMessage(), e);
            error(response, "报修状态更新失败，请稍后重试");
        }
    }

    /**
     * 取消报修
     * PUT /api/repairs/{id}/cancel
     */
    private void cancelRepair(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long repairId = getIdFromPath(request);
            Long userId = getCurrentUserId(request);
            if (repairId == null || userId == null) {
                badRequest(response, "无效的报修ID或用户ID");
                return;
            }
            boolean success = repairService.cancelRepair(repairId, userId);
            if (success) {
                writeJson(response, ApiResponse.success("报修取消成功"));
            } else {
                badRequest(response, "报修取消失败");
            }
        } catch (SQLException e) {
            logger.error("取消报修失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("取消报修异常: " + e.getMessage(), e);
            error(response, "报修取消失败，请稍后重试");
        }
    }

    /**
     * 更新报修记录
     * PUT /api/repairs/{id}
     */
    private void updateRepair(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long repairId = getIdFromPath(request);
            Long userId = getCurrentUserId(request);
            if (repairId == null || userId == null) {
                badRequest(response, "无效的报修ID或用户ID");
                return;
            }
            Repair repair = parseRequestBody(request, Repair.class);
            repair.setId(repairId);
            boolean success = repairService.updateRepair(repair, userId);
            if (success) {
                writeJson(response, ApiResponse.success("报修更新成功"));
            } else {
                badRequest(response, "报修更新失败");
            }
        } catch (SQLException e) {
            logger.error("更新报修记录失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("更新报修记录异常: " + e.getMessage(), e);
            error(response, "报修更新失败，请稍后重试");
        }
    }
    
    /**
     * 提交报修评价
     * POST /api/repairs/{id}/evaluate
     */
    private void submitRepairEvaluation(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long repairId = getIdFromPath(request);
            Long userId = getCurrentUserId(request);
            if (repairId == null || userId == null) {
                badRequest(response, "无效的报修ID或用户ID");
                return;
            }
            Map<String, Object> requestBody = parseRequestBody(request, Map.class);
            String evaluationContent = (String) requestBody.get("evaluationContent");
            Integer evaluationScore = ((Number) requestBody.get("evaluationScore")).intValue();
            boolean success = repairService.submitRepairEvaluation(repairId, userId, evaluationContent, evaluationScore);
            if (success) {
                writeJson(response, ApiResponse.success("评价提交成功"));
            } else {
                badRequest(response, "评价提交失败");
            }
        } catch (SQLException e) {
            logger.error("提交评价失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("提交评价异常: " + e.getMessage(), e);
            error(response, "评价提交失败，请稍后重试");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        super.doGet(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        super.doPost(request, response);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        super.doPut(request, response);
    }
    
    /**
     * 保存报修图片文件
     * @param fileItem 文件项
     * @param userId 用户ID
     * @return 图片存储路径（相对于应用根目录）
     * @throws Exception Exception
     */
    private String saveRepairImage(FileItem fileItem, Long userId) throws Exception {
        // 创建存储目录（按日期分类）
        String dateDir = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String storagePath = UPLOAD_DIR + File.separator + dateDir;
        String absolutePath = getServletContext().getRealPath("/") + storagePath;

        File directory = new File(absolutePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // 生成唯一文件名
        String extension = FORMAT_EXTENSIONS.get(fileItem.getContentType());
        String fileName = userId + "_" + System.currentTimeMillis() + extension;

        // 保存文件
        String filePath = storagePath + File.separator + fileName;
        File uploadedFile = new File(getServletContext().getRealPath("/"), filePath);
        fileItem.write(uploadedFile);

        logger.info("报修图片上传成功: " + filePath);
        return filePath;
    }
    
    /**
     * 删除已上传的图片
     * @param imagePaths 图片路径列表
     */
    private void deleteUploadedImages(List<String> imagePaths) {
        if (imagePaths != null && !imagePaths.isEmpty()) {
            for (String imagePath : imagePaths) {
                try {
                    Files.deleteIfExists(Paths.get(getServletContext().getRealPath("/"), imagePath));
                    logger.info("删除图片成功: " + imagePath);
                } catch (IOException e) {
                    logger.error("删除图片失败: " + e.getMessage(), e);
                }
            }
        }
    }
}