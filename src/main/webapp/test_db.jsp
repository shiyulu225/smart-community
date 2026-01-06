<%@ page import="java.sql.*" %>
<%
    // 数据库连接信息
    String url = "jdbc:mysql://localhost:3306/smart_community?useSSL=false&characterEncoding=utf8&serverTimezone=Asia/Shanghai";
    String username = "root";
    String password = "123456";
    
    Connection conn = null;
    Statement stmt = null;
    ResultSet rs = null;
    
    try {
        // 加载驱动
        Class.forName("com.mysql.cj.jdbc.Driver");
        
        // 获取连接
        conn = DriverManager.getConnection(url, username, password);
        out.println("数据库连接成功!<br/>");
        
        // 查询testadmin用户
        stmt = conn.createStatement();
        String sql = "SELECT id, username, password, salt, role, status FROM user WHERE username = 'testadmin'";
        rs = stmt.executeQuery(sql);
        
        if (rs.next()) {
            out.println("用户存在:<br/>");
            out.println("ID: " + rs.getLong("id") + "<br/>");
            out.println("用户名: " + rs.getString("username") + "<br/>");
            out.println("密码: " + rs.getString("password") + "<br/>");
            out.println("盐值: " + rs.getString("salt") + "<br/>");
            out.println("角色: " + rs.getInt("role") + "<br/>");
            out.println("状态: " + rs.getInt("status") + "<br/>");
        } else {
            out.println("用户不存在!<br/>");
            
            // 尝试查询所有用户
            out.println("<br/>所有用户列表:<br/>");
            sql = "SELECT id, username, role, status FROM user LIMIT 10";
            rs.close();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                out.println("ID: " + rs.getLong("id") + ", 用户名: " + rs.getString("username") + ", 角色: " + rs.getInt("role") + ", 状态: " + rs.getInt("status") + "<br/>");
            }
        }
        
    } catch (ClassNotFoundException e) {
        out.println("驱动加载失败: " + e.getMessage() + "<br/>");
        e.printStackTrace(new java.io.PrintWriter(out));
    } catch (SQLException e) {
        out.println("数据库操作失败: " + e.getMessage() + "<br/>");
        e.printStackTrace(new java.io.PrintWriter(out));
    } finally {
        // 关闭资源
        if (rs != null) try { rs.close(); } catch (SQLException e) {};
        if (stmt != null) try { stmt.close(); } catch (SQLException e) {};
        if (conn != null) try { conn.close(); } catch (SQLException e) {};
    }
%>