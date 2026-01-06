package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.BaseDAO;
import com.smartcommunity.model.BaseEntity;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 基础DAO实现类
 * 实现BaseDAO接口中的通用数据库操作方法
 * @param <T> 实体类型
 */
public abstract class BaseDAOImpl<T> implements BaseDAO<T> {
    private static final Logger logger = LogManager.getLogger(BaseDAOImpl.class);
    private Class<T> entityClass;

    // 构造方法，获取泛型类型
    @SuppressWarnings("unchecked")
    public BaseDAOImpl() {
        // 获取当前类的父类的泛型参数
        entityClass = (Class<T>) ((java.lang.reflect.ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, T entity) throws SQLException {
        // 子类实现
        throw new UnsupportedOperationException("insert方法需要子类实现");
    }

    /**
     * 根据ID删除数据
     * @param conn 数据库连接
     * @param id 主键ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        // 子类实现
        throw new UnsupportedOperationException("deleteById方法需要子类实现");
    }

    /**
     * 更新数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, T entity) throws SQLException {
        // 子类实现
        throw new UnsupportedOperationException("update方法需要子类实现");
    }

    /**
     * 根据ID查询数据
     * @param conn 数据库连接
     * @param id 主键ID
     * @return 实体对象
     * @throws SQLException SQLException
     */
    @Override
    public T selectById(Connection conn, Long id) throws SQLException {
        // 子类实现
        throw new UnsupportedOperationException("selectById方法需要子类实现");
    }

    /**
     * 查询所有数据
     * @param conn 数据库连接
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    @Override
    public List<T> selectAll(Connection conn) throws SQLException {
        // 子类实现
        throw new UnsupportedOperationException("selectAll方法需要子类实现");
    }

    /**
     * 根据条件查询记录数
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param args 参数数组
     * @return 记录数
     * @throws SQLException SQLException
     */
    @Override
    public long getCount(Connection conn, String sql, Object... args) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
        } finally {
            closeResource(null, ps, rs);
        }
        return 0;
    }

    /**
     * 根据条件查询数据
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param args 参数数组
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    @Override
    public List<T> query(Connection conn, String sql, Object... args) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<T> list = new ArrayList<>();

        try {
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            rs = ps.executeQuery();
            ResultSetMetaData rsmd = rs.getMetaData();
            int columnCount = rsmd.getColumnCount();

            while (rs.next()) {
                T entity;
                try {
                    entity = entityClass.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    logger.error("创建实体对象失败: " + e.getMessage(), e);
                    throw new RuntimeException("创建实体对象失败", e);
                }
                for (int i = 0; i < columnCount; i++) {
                    Object columnValue = rs.getObject(i + 1);
                    String columnLabel = rsmd.getColumnLabel(i + 1);
                    
                    // 特别为id字段添加详细日志
                    if ("id".equalsIgnoreCase(columnLabel)) {
                        logger.debug("===== 处理ID字段开始 =====");
                        logger.debug("数据库列索引: " + (i + 1));
                        logger.debug("数据库列名: " + columnLabel);
                        logger.debug("数据库原始值: " + columnValue);
                        logger.debug("数据库值类型: " + (columnValue != null ? columnValue.getClass().getName() : "null"));
                    }
                    
                    // 将下划线命名转换为驼峰命名
                    String fieldName = convertUnderscoreToCamelCase(columnLabel);
                    
                    if ("id".equalsIgnoreCase(columnLabel)) {
                        logger.debug("转换后的字段名: " + fieldName);
                    }
                    
                    // 反射设置属性值，支持继承字段
                    Field field = null;
                    Class<?> currentClass = entityClass;
                    logger.debug("数据库字段 '" + columnLabel + "' 转换为实体字段 '" + fieldName + "'，值为: " + columnValue + "，值类型: " + (columnValue != null ? columnValue.getClass().getName() : "null"));
                    while (field == null && currentClass != null) {
                        try {
                            field = currentClass.getDeclaredField(fieldName);
                            logger.debug("在类 '" + currentClass.getName() + "' 中找到字段 '" + fieldName + "'");
                            
                            if ("id".equalsIgnoreCase(columnLabel)) {
                                logger.debug("找到的字段类型: " + field.getType().getName());
                                logger.debug("找到的字段所在类: " + field.getDeclaringClass().getName());
                            }
                        } catch (NoSuchFieldException e) {
                            logger.debug("在类 '" + currentClass.getName() + "' 中未找到字段 '" + fieldName + "'，尝试父类");
                            currentClass = currentClass.getSuperclass();
                        }
                    }
                    if (field != null) {
                        field.setAccessible(true);
                        // 添加类型转换处理
                        Object valueToSet = columnValue;
                        if (columnValue instanceof BigDecimal) {
                            BigDecimal bigDecimalValue = (BigDecimal) columnValue;
                            if (field.getType() == Double.class || field.getType() == double.class) {
                                valueToSet = bigDecimalValue.doubleValue();
                            } else if (field.getType() == Integer.class || field.getType() == int.class) {
                                valueToSet = bigDecimalValue.intValue();
                            } else if (field.getType() == Long.class || field.getType() == long.class) {
                                valueToSet = bigDecimalValue.longValue();
                            }
                        } else if (columnValue instanceof Boolean) {
                            Boolean booleanValue = (Boolean) columnValue;
                            if (field.getType() == Integer.class || field.getType() == int.class) {
                                valueToSet = booleanValue ? 1 : 0;
                            }
                        } else if (columnValue instanceof Timestamp) {
                            Timestamp timestampValue = (Timestamp) columnValue;
                            if (field.getType() == Date.class || field.getType() == java.util.Date.class) {
                                valueToSet = new java.util.Date(timestampValue.getTime());
                            }
                        } else if (columnValue instanceof java.time.LocalDateTime) {
                            java.time.LocalDateTime localDateTimeValue = (java.time.LocalDateTime) columnValue;
                            if (field.getType() == Date.class || field.getType() == java.util.Date.class) {
                                valueToSet = java.util.Date.from(localDateTimeValue.atZone(java.time.ZoneId.systemDefault()).toInstant());
                            }
                        } else if (columnValue instanceof Long) {
                            Long longValue = (Long) columnValue;
                            if (field.getType() == Long.class || field.getType() == long.class) {
                                valueToSet = longValue;
                            } else if (field.getType() == Integer.class || field.getType() == int.class) {
                                valueToSet = longValue.intValue();
                            }
                        } else if (columnValue instanceof Integer) {
                            Integer intValue = (Integer) columnValue;
                            if (field.getType() == Integer.class || field.getType() == int.class) {
                                valueToSet = intValue;
                            }
                        }
                        
                        if ("id".equalsIgnoreCase(columnLabel)) {
                            logger.debug("转换后的值: " + valueToSet);
                            logger.debug("转换后的值类型: " + (valueToSet != null ? valueToSet.getClass().getName() : "null"));
                            logger.debug("准备设置到实体: " + entity.getClass().getName());
                            logger.debug("实体当前id值: " + (entity instanceof BaseEntity ? ((BaseEntity)entity).getId() : "N/A"));
                        }
                        
                        field.set(entity, valueToSet);
                        
                        if ("id".equalsIgnoreCase(columnLabel)) {
                            logger.debug("设置后实体id值: " + (entity instanceof BaseEntity ? ((BaseEntity)entity).getId() : "N/A"));
                            logger.debug("===== 处理ID字段结束 =====");
                        }
                        
                        String typeInfo = (valueToSet != null) ? " (类型: " + valueToSet.getClass().getName() + ")" : " (类型: null)";
                        logger.debug("成功为实体字段 '" + fieldName + "' 设置值: " + valueToSet + typeInfo);
                    } else {
                        logger.debug("未找到字段 '" + fieldName + "'，跳过设置");
                    }
                }
                list.add(entity);
            }
        } catch (IllegalAccessException e) {
            logger.error("反射创建实体对象失败: " + e.getMessage(), e);
            throw new SQLException("查询数据失败: " + e.getMessage(), e);
        } finally {
            closeResource(null, ps, rs);
        }
        return list;
    }

    /**
     * 关闭资源
     * @param conn Connection
     * @param ps PreparedStatement
     * @param rs ResultSet
     */
    @Override
    public void closeResource(Connection conn, PreparedStatement ps, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                logger.error("关闭ResultSet失败: " + e.getMessage(), e);
            }
        }
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                logger.error("关闭PreparedStatement失败: " + e.getMessage(), e);
            }
        }
        if (conn != null) {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 通用的增删改操作
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param args 参数数组
     * @return 影响的行数
     * @throws SQLException SQLException
     */
    protected int update(Connection conn, String sql, Object... args) throws SQLException {
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            return ps.executeUpdate();
        } finally {
            closeResource(null, ps, null);
        }
    }
    
    /**
     * 通用的增删改操作，支持获取自动生成的主键
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param entity 实体对象（用于设置自动生成的主键）
     * @param args 参数数组
     * @return 影响的行数
     * @throws SQLException SQLException
     */
    protected int updateWithGeneratedKeys(Connection conn, String sql, T entity, Object... args) throws SQLException {
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            
            int affectedRows = ps.executeUpdate();
            
            // 如果插入成功，设置自动生成的主键
            if (affectedRows > 0 && entity != null) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next() && entity instanceof BaseEntity) {
                        BaseEntity baseEntity = (BaseEntity) entity;
                        long id = generatedKeys.getLong(1);
                        baseEntity.setId(id);
                    }
                }
            }
            
            return affectedRows;
        } finally {
            closeResource(null, ps, null);
        }
    }

    /**
     * 通用的查询操作，返回单个实体对象
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param args 参数数组
     * @return 实体对象
     * @throws SQLException SQLException
     */
    protected T queryForObject(Connection conn, String sql, Object... args) throws SQLException {
        List<T> list = query(conn, sql, args);
        return list.isEmpty() ? null : list.get(0);
    }
    
    /**
     * 通用的查询操作，返回单个实体对象（支持Class参数）
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param clazz 实体类
     * @param args 参数数组
     * @return 实体对象
     * @throws SQLException SQLException
     */
    protected <E> E queryForObject(Connection conn, String sql, Class<E> clazz, Object... args) throws SQLException {
        List<E> list = queryForList(conn, sql, clazz, args);
        return list.isEmpty() ? null : list.get(0);
    }
    
    /**
     * 通用的查询操作，返回多个实体对象列表
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param args 参数数组
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    protected List<T> queryForList(Connection conn, String sql, Object... args) throws SQLException {
        return query(conn, sql, args);
    }
    
    /**
     * 通用的查询操作，返回多个实体对象列表（支持Class参数）
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param clazz 实体类
     * @param args 参数数组
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    protected <E> List<E> queryForList(Connection conn, String sql, Class<E> clazz, Object... args) throws SQLException {
        // 直接使用通用查询方法，传入目标类
        return queryWithClass(conn, sql, clazz, args);
    }
    
    /**
     * 带类参数的通用查询方法
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param clazz 目标实体类
     * @param args 参数数组
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    protected <E> List<E> queryWithClass(Connection conn, String sql, Class<E> clazz, Object... args) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<E> list = new ArrayList<>();

        try {
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            rs = ps.executeQuery();
            ResultSetMetaData rsmd = rs.getMetaData();
            int columnCount = rsmd.getColumnCount();

            while (rs.next()) {
                E entity;
                try {
                    entity = clazz.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    logger.error("创建实体对象失败: " + e.getMessage(), e);
                    throw new RuntimeException("创建实体对象失败", e);
                }
                for (int i = 0; i < columnCount; i++) {
                    Object columnValue = rs.getObject(i + 1);
                    String columnLabel = rsmd.getColumnLabel(i + 1);
                    
                    // 将下划线命名转换为驼峰命名
                    String fieldName = convertUnderscoreToCamelCase(columnLabel);
                    
                    // 反射设置属性值，支持继承字段
                    Field field = null;
                    Class<?> currentClass = clazz;
                    logger.debug("数据库字段 '" + columnLabel + "' 转换为实体字段 '" + fieldName + "'，值为: " + columnValue + "，值类型: " + (columnValue != null ? columnValue.getClass().getName() : "null"));
                    while (field == null && currentClass != null) {
                        try {
                            field = currentClass.getDeclaredField(fieldName);
                            logger.debug("在类 '" + currentClass.getName() + "' 中找到字段 '" + fieldName + "'");
                        } catch (NoSuchFieldException e) {
                            logger.debug("在类 '" + currentClass.getName() + "' 中未找到字段 '" + fieldName + "'，尝试父类");
                            currentClass = currentClass.getSuperclass();
                        }
                    }
                    if (field != null) {
                        field.setAccessible(true);
                        // 添加类型转换处理
                        Object valueToSet = columnValue;
                        if (columnValue instanceof BigDecimal) {
                            BigDecimal bigDecimalValue = (BigDecimal) columnValue;
                            if (field.getType() == Double.class || field.getType() == double.class) {
                                valueToSet = bigDecimalValue.doubleValue();
                            } else if (field.getType() == Integer.class || field.getType() == int.class) {
                                valueToSet = bigDecimalValue.intValue();
                            } else if (field.getType() == Long.class || field.getType() == long.class) {
                                valueToSet = bigDecimalValue.longValue();
                            }
                        } else if (columnValue instanceof Boolean) {
                            Boolean booleanValue = (Boolean) columnValue;
                            if (field.getType() == Integer.class || field.getType() == int.class) {
                                valueToSet = booleanValue ? 1 : 0;
                            }
                        } else if (columnValue instanceof Timestamp) {
                            Timestamp timestampValue = (Timestamp) columnValue;
                            if (field.getType() == Date.class || field.getType() == java.util.Date.class) {
                                valueToSet = new java.util.Date(timestampValue.getTime());
                            }
                        } else if (columnValue instanceof java.time.LocalDateTime) {
                            java.time.LocalDateTime localDateTimeValue = (java.time.LocalDateTime) columnValue;
                            if (field.getType() == Date.class || field.getType() == java.util.Date.class) {
                                valueToSet = java.util.Date.from(localDateTimeValue.atZone(java.time.ZoneId.systemDefault()).toInstant());
                            }
                        } else if (columnValue instanceof Long) {
                            Long longValue = (Long) columnValue;
                            if (field.getType() == Long.class || field.getType() == long.class) {
                                valueToSet = longValue;
                            } else if (field.getType() == Integer.class || field.getType() == int.class) {
                                valueToSet = longValue.intValue();
                            }
                        } else if (columnValue instanceof Integer) {
                            Integer intValue = (Integer) columnValue;
                            if (field.getType() == Integer.class || field.getType() == int.class) {
                                valueToSet = intValue;
                            }
                        }
                        field.set(entity, valueToSet);
                        String typeInfo = (valueToSet != null) ? " (类型: " + valueToSet.getClass().getName() + ")" : " (类型: null)";
                        logger.debug("成功为实体字段 '" + fieldName + "' 设置值: " + valueToSet + typeInfo);
                    } else {
                        logger.debug("未找到字段 '" + fieldName + "'，跳过设置");
                    }
                }
                list.add(entity);
            }
        } catch (IllegalAccessException e) {
            logger.error("反射创建实体对象失败: " + e.getMessage(), e);
            throw new SQLException("查询数据失败: " + e.getMessage(), e);
        } finally {
            closeResource(null, ps, rs);
        }
        return list;
    }
    
    /**
     * 获取数据库连接
     * @return Connection
     * @throws SQLException SQLException
     */
    protected Connection getConnection() throws SQLException {
        return DBUtil.getConnection();
    }

    /**
     * 将下划线命名转换为驼峰命名
     * @param underscoreName 下划线命名的字符串
     * @return 驼峰命名的字符串
     */
    private String convertUnderscoreToCamelCase(String underscoreName) {
        if (underscoreName == null || underscoreName.isEmpty()) {
            return underscoreName;
        }
        
        StringBuilder result = new StringBuilder();
        boolean nextUpperCase = false;
        for (int i = 0; i < underscoreName.length(); i++) {
            char currentChar = underscoreName.charAt(i);
            if (currentChar == '_') {
                nextUpperCase = true;
            } else if (nextUpperCase) {
                result.append(Character.toUpperCase(currentChar));
                nextUpperCase = false;
            } else {
                result.append(Character.toLowerCase(currentChar));
            }
        }
        String camelCaseName = result.toString();
        logger.debug("下划线命名 '" + underscoreName + "' 转换为驼峰命名 '" + camelCaseName + "'");
        return camelCaseName;
    }

    /**
     * 设置实体对象的基础属性（创建时间、更新时间等）
     * @param entity 实体对象
     * @param isInsert 是否为插入操作
     */
    protected void setBaseEntityProperties(T entity, boolean isInsert) {
        if (entity instanceof BaseEntity) {
            BaseEntity baseEntity = (BaseEntity) entity;
            Date now = new Date();
            if (isInsert) {
                baseEntity.setCreateTime(now);
                baseEntity.setDeleted(0);
                baseEntity.setVersion(1);
            }
            baseEntity.setUpdateTime(now);
        }
    }
}