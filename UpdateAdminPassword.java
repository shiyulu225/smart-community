import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.security.MessageDigest;

public class UpdateAdminPassword {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/smart_community?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false";
        String username = "root";
        String password = "syl200402";
        String adminUsername = "testadmin";
        String newPassword = "testadmin123";
        String salt = "admin123"; // 数据库中的实际盐值

        try {
            // 加载驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            // 建立连接
            Connection conn = DriverManager.getConnection(url, username, password);
            
            // 先查询当前的用户信息
            String selectSql = "SELECT * FROM user WHERE username = ?";
            PreparedStatement selectStmt = conn.prepareStatement(selectSql);
            selectStmt.setString(1, adminUsername);
            ResultSet rs = selectStmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("当前用户信息：");
                System.out.println("ID: " + rs.getLong("id"));
                System.out.println("用户名: " + rs.getString("username"));
                System.out.println("当前密码: " + rs.getString("password"));
                System.out.println("盐值: " + rs.getString("salt"));
                
                // 计算新的加密密码
                String encryptedPassword = encryptPassword(newPassword, salt);
                System.out.println("\n新密码加密结果: " + encryptedPassword);
                
                // 更新密码
                String updateSql = "UPDATE user SET password = ? WHERE username = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setString(1, encryptedPassword);
                updateStmt.setString(2, adminUsername);
                
                int rows = updateStmt.executeUpdate();
                System.out.println("\n更新结果: " + rows + " 行受影响");
                
                // 验证更新
                rs = selectStmt.executeQuery();
                if (rs.next()) {
                    System.out.println("更新后的密码: " + rs.getString("password"));
                }
                
                updateStmt.close();
            } else {
                System.out.println("未找到用户: " + adminUsername);
            }
            
            rs.close();
            selectStmt.close();
            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String encryptPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String saltedPassword = password + salt;
            byte[] hash = md.digest(saltedPassword.getBytes("UTF-8"));
            
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }
}