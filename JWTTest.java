import com.smartcommunity.model.User;
import com.smartcommunity.utils.JWTUtil;

/**
 * JWT工具类测试
 */
public class JWTTest {
    public static void main(String[] args) {
        System.out.println("开始测试JWTUtil...");
        
        // 创建测试用户
        User testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testadmin");
        testUser.setRole(1);
        testUser.setAuthStatus(1);
        
        try {
            // 生成令牌
            System.out.println("\n1. 生成JWT令牌...");
            String token = JWTUtil.generateToken(testUser);
            System.out.println("生成的令牌: " + token);
            
            // 验证令牌
            System.out.println("\n2. 验证JWT令牌...");
            boolean isValid = JWTUtil.validateToken(token);
            System.out.println("令牌是否有效: " + isValid);
            
            // 解析令牌
            System.out.println("\n3. 解析JWT令牌...");
            Long userId = JWTUtil.getUserIdFromToken(token);
            String username = JWTUtil.getUsernameFromToken(token);
            Integer role = JWTUtil.getRoleFromToken(token);
            Integer authStatus = JWTUtil.getAuthStatusFromToken(token);
            
            System.out.println("解析结果:");
            System.out.println("  用户ID: " + userId);
            System.out.println("  用户名: " + username);
            System.out.println("  角色: " + role);
            System.out.println("  认证状态: " + authStatus);
            
            System.out.println("\nJWTUtil测试完成！");
            
        } catch (Exception e) {
            System.err.println("测试过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}