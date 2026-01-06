package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.service.UserService;
import com.smartcommunity.service.impl.UserServiceImpl;
import com.smartcommunity.utils.ConfigManager;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 居民实名认证Servlet
 * 处理身份证图片上传和实名认证请求
 */
@WebServlet(name = "RealNameAuthServlet", urlPatterns = "/api/users/auth/image")
public class RealNameAuthServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(RealNameAuthServlet.class);
    private UserService userService = new UserServiceImpl();

    // 图片存储根目录
    private static final String UPLOAD_DIR = "id_card_images";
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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 检查请求是否为multipart类型
        if (!ServletFileUpload.isMultipartContent(request)) {
            badRequest(response, "请求格式错误，必须为multipart/form-data");
            return;
        }

        try {
            // 配置文件上传
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);
            upload.setFileSizeMax(MAX_FILE_SIZE);

            // 获取所有表单字段
            List<FileItem> formItems = upload.parseRequest(request);

            // 解析表单数据
            Map<String, String> formData = new HashMap<>();
            FileItem imageFileItem = null;

            for (FileItem item : formItems) {
                if (item.isFormField()) {
                    // 普通表单字段
                    formData.put(item.getFieldName(), item.getString("UTF-8"));
                } else {
                    // 文件字段
                    imageFileItem = item;
                }
            }

            // 验证必要的表单字段
            String userIdStr = formData.get("userId");
            String realName = formData.get("realName");
            String idCard = formData.get("idCard");

            if (userIdStr == null || realName == null || idCard == null) {
                badRequest(response, "缺少必要参数");
                return;
            }

            Long userId = Long.parseLong(userIdStr);

            // 验证文件
            if (imageFileItem == null || imageFileItem.getSize() == 0) {
                badRequest(response, "请选择身份证图片");
                return;
            }

            // 验证文件大小
            if (imageFileItem.getSize() > MAX_FILE_SIZE) {
                badRequest(response, "图片大小不能超过5MB");
                return;
            }

            // 验证文件格式
            String contentType = imageFileItem.getContentType();
            if (!SUPPORTED_FORMATS.contains(contentType)) {
                badRequest(response, "图片格式不正确，支持jpg/png格式");
                return;
            }

            // 保存文件
            String imagePath = saveImage(imageFileItem, userId);

            // 调用服务层完成实名认证
            boolean success = userService.applyRealNameAuthWithImage(userId, realName, idCard, imagePath);

            if (success) {
                success(response, ApiResponse.success("实名认证成功"));
            } else {
                // 删除已上传的图片
                Files.deleteIfExists(Paths.get(getServletContext().getRealPath("/"), imagePath));
                error(response, "实名认证失败");
            }

        } catch (NumberFormatException e) {
            logger.error("用户ID格式错误: " + e.getMessage(), e);
            badRequest(response, "用户ID格式错误");
        } catch (SQLException e) {
            logger.error("实名认证失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (org.apache.commons.fileupload.FileUploadBase.FileSizeLimitExceededException e) {
            logger.error("图片大小超过限制: " + e.getMessage(), e);
            badRequest(response, "图片大小不能超过5MB");
        } catch (Exception e) {
            logger.error("实名认证异常: " + e.getMessage(), e);
            error(response, "实名认证失败，请稍后重试");
        }
    }

    /**
     * 保存身份证图片
     * @param fileItem 文件项
     * @param userId 用户ID
     * @return 图片存储路径（相对于应用根目录）
     * @throws IOException IOException
     * @throws Exception 其他异常
     */
    private String saveImage(FileItem fileItem, Long userId) throws Exception {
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

        logger.info("身份证图片上传成功: " + filePath);
        return filePath;
    }
}