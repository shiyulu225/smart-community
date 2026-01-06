package com.smartcommunity.utils;

import org.apache.commons.dbcp2.BasicDataSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;

public class DBUtil {
    private static final Logger logger = LogManager.getLogger(DBUtil.class);
    private static BasicDataSource dataSource = null;

    // 静态初始化块，创建数据库连接池
    static {
        try {
            dataSource = new BasicDataSource();
            dataSource.setDriverClassName(ConfigManager.getDbProperty("jdbc.driverClassName"));
            dataSource.setUrl(ConfigManager.getDbProperty("jdbc.url"));
            dataSource.setUsername(ConfigManager.getDbProperty("jdbc.username"));
            dataSource.setPassword(ConfigManager.getDbProperty("jdbc.password"));

            // 设置连接池参数
            dataSource.setInitialSize(ConfigManager.getDbInitialSize());
            dataSource.setMaxTotal(ConfigManager.getDbMaxTotal());
            dataSource.setMaxIdle(Integer.parseInt(ConfigManager.getDbProperty("jdbc.maxIdle", "10")));
            dataSource.setMinIdle(Integer.parseInt(ConfigManager.getDbProperty("jdbc.minIdle", "3")));
            dataSource.setMaxWaitMillis(Long.parseLong(ConfigManager.getDbProperty("jdbc.maxWaitMillis", "10000")));
            dataSource.setDefaultAutoCommit(Boolean.parseBoolean(ConfigManager.getDbProperty("jdbc.defaultAutoCommit", "true")));
            dataSource.setValidationQuery(ConfigManager.getDbProperty("jdbc.validationQuery", "SELECT 1 FROM dual"));
            dataSource.setTestOnBorrow(Boolean.parseBoolean(ConfigManager.getDbProperty("jdbc.testOnBorrow", "true")));
            dataSource.setTestOnReturn(Boolean.parseBoolean(ConfigManager.getDbProperty("jdbc.testOnReturn", "false")));
            dataSource.setTestWhileIdle(Boolean.parseBoolean(ConfigManager.getDbProperty("jdbc.testWhileIdle", "true")));
            dataSource.setTimeBetweenEvictionRunsMillis(Long.parseLong(ConfigManager.getDbProperty("jdbc.timeBetweenEvictionRunsMillis", "60000")));
            dataSource.setMinEvictableIdleTimeMillis(Long.parseLong(ConfigManager.getDbProperty("jdbc.minEvictableIdleTimeMillis", "300000")));

            logger.info("数据库连接池初始化成功");
        } catch (Exception e) {
            logger.error("数据库连接池初始化失败: " + e.getMessage(), e);
            throw new RuntimeException("数据库连接池初始化失败", e);
        }
    }

    /**
     * 获取数据库连接
     * @return Connection
     * @throws SQLException SQLException
     */
    public static Connection getConnection() throws SQLException {
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            logger.error("获取数据库连接失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 关闭数据库连接
     * @param conn Connection
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.error("关闭数据库连接失败: " + e.getMessage(), e);
            }
        }
    }

    /**
     * 开始事务
     * @param conn Connection
     * @throws SQLException SQLException
     */
    public static void beginTransaction(Connection conn) throws SQLException {
        if (conn != null) {
            try {
                conn.setAutoCommit(false);
            } catch (SQLException e) {
                logger.error("开始事务失败: " + e.getMessage(), e);
                throw e;
            }
        }
    }

    /**
     * 提交事务
     * @param conn Connection
     * @throws SQLException SQLException
     */
    public static void commitTransaction(Connection conn) throws SQLException {
        if (conn != null) {
            try {
                conn.commit();
            } catch (SQLException e) {
                logger.error("提交事务失败: " + e.getMessage(), e);
                throw e;
            }
        }
    }

    /**
     * 回滚事务
     * @param conn Connection
     * @throws SQLException SQLException
     */
    public static void rollbackTransaction(Connection conn) throws SQLException {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                logger.error("回滚事务失败: " + e.getMessage(), e);
                throw e;
            }
        }
    }

    /**
     * 获取连接池
     * @return BasicDataSource
     */
    public static BasicDataSource getDataSource() {
        return dataSource;
    }
}