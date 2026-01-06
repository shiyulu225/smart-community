package com.smartcommunity.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Hashtable;

/**
 * 二维码生成工具类
 */
public class QRCodeUtil {
    // 二维码默认宽度
    private static final int DEFAULT_WIDTH = 300;
    // 二维码默认高度
    private static final int DEFAULT_HEIGHT = 300;
    // 二维码默认格式
    private static final String DEFAULT_FORMAT = "PNG";
    // 二维码颜色设置
    private static final int BLACK = 0xFF000000; // 二维码颜色
    private static final int WHITE = 0xFFFFFFFF; // 背景颜色

    /**
     * 生成二维码
     * @param content 二维码内容
     * @return 二维码字节数组
     */
    public static byte[] generateQRCode(String content) throws IOException {
        return generateQRCode(content, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_FORMAT);
    }

    /**
     * 生成二维码
     * @param content 二维码内容
     * @param width 宽度
     * @param height 高度
     * @param format 格式
     * @return 二维码字节数组
     */
    public static byte[] generateQRCode(String content, int width, int height, String format) throws IOException {
        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("二维码内容不能为空");
        }

        // 配置二维码参数
        Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8"); // 设置字符集编码
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H); // 设置纠错等级
        hints.put(EncodeHintType.MARGIN, 1); // 设置边距

        try {
            // 生成二维码矩阵
            BitMatrix bitMatrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, width, height, hints);
            // 转换为BufferedImage
            BufferedImage image = toBufferedImage(bitMatrix);
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, format, outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new IOException("生成二维码失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将BitMatrix转换为BufferedImage
     * @param matrix 二维码矩阵
     * @return BufferedImage对象
     */
    private static BufferedImage toBufferedImage(BitMatrix matrix) {
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setRGB(x, y, matrix.get(x, y) ? BLACK : WHITE);
            }
        }

        return image;
    }

    /**
     * 生成活动签到二维码
     * @param activityId 活动ID
     * @param baseUrl 基础URL
     * @return 二维码字节数组
     */
    public static byte[] generateActivityQRCode(Long activityId, String baseUrl) throws IOException {
        if (activityId == null || activityId <= 0) {
            throw new IllegalArgumentException("活动ID无效");
        }
        if (baseUrl == null || baseUrl.isEmpty()) {
            throw new IllegalArgumentException("基础URL不能为空");
        }

        // 构建签到URL
        String signUrl = baseUrl + "/api/activities/" + activityId + "/sign-check";
        // 生成二维码
        return generateQRCode(signUrl);
    }
}
