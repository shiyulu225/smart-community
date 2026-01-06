package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.MessageDAO;
import com.smartcommunity.model.Message;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 消息数据访问实现类
 */
public class MessageDAOImpl extends BaseDAOImpl<Message> implements MessageDAO {
    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO message (sender_id, receiver_id, title, content, type, status, " +
            "important, read_time, sender_name, receiver_name, create_time, update_time, " +
            "creator_id, updater_id, deleted, version) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = "UPDATE message SET sender_id = ?, receiver_id = ?, title = ?, content = ?, " +
            "type = ?, status = ?, important = ?, read_time = ?, sender_name = ?, receiver_name = ?, update_time = ?, " +
            "updater_id = ?, deleted = ?, version = ? " +
            "WHERE id = ? AND version = ?";
    
    private static final String DELETE_SQL = "DELETE FROM message WHERE id = ?";
    
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM message WHERE id = ?";
    
    private static final String SELECT_BY_RECEIVER_ID_SQL = "SELECT * FROM message WHERE receiver_id = ? " +
            "AND (? IS NULL OR status = ?) " +
            "AND (? IS NULL OR type = ?) " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String COUNT_UNREAD_SQL = "SELECT COUNT(*) FROM message WHERE receiver_id = ? AND status = ?";
    
    private static final String UPDATE_STATUS_TO_READ_SQL = "UPDATE message SET status = ?, read_time = ? WHERE receiver_id = ? AND status = ?";
    
    private static final String UPDATE_STATUS_TO_READ_BY_IDS_SQL = "UPDATE message SET status = ?, read_time = ? " +
            "WHERE receiver_id = ? AND status = ? AND id IN ";
    
    private static final String SELECT_BY_SENDER_ID_SQL = "SELECT * FROM message WHERE sender_id = ? " +
            "AND (? IS NULL OR status = ?) " +
            "AND (? IS NULL OR type = ?) " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String SELECT_SYSTEM_ANNOUNCEMENTS_SQL = "SELECT * FROM message WHERE type = ? " +
            "AND (? IS NULL OR status = ?) " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String BATCH_DELETE_SQL = "UPDATE message SET status = ? WHERE id IN " +
            "AND (sender_id = ? OR receiver_id = ?)";
    
    @Override
    public List<Message> selectByReceiverId(Connection conn, Long receiverId, Integer status, 
                                           Integer type, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_RECEIVER_ID_SQL, receiverId, status, status, type, type, limit, offset);
    }
    
    @Override
    public int countUnreadByReceiverId(Connection conn, Long receiverId) throws SQLException {
        ResultSet rs = null;
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(COUNT_UNREAD_SQL);
            ps.setLong(1, receiverId);
            ps.setInt(2, Message.STATUS_UNREAD);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
                closeResource(null, ps, rs);
            }
    }
    
    @Override
    public int updateStatusToRead(Connection conn, Long receiverId, List<Long> messageIds) throws SQLException {
        if (messageIds == null || messageIds.isEmpty()) {
            // 更新所有未读消息
            PreparedStatement ps = null;
            try {
                ps = conn.prepareStatement(UPDATE_STATUS_TO_READ_SQL);
                ps.setInt(1, Message.STATUS_READ);
                ps.setTimestamp(2, new java.sql.Timestamp(new Date().getTime()));
                ps.setLong(3, receiverId);
                ps.setInt(4, Message.STATUS_UNREAD);
                return ps.executeUpdate();
            } finally {
                closeResource(null, ps, null);
            }
        } else {
            // 更新指定ID的消息
            StringBuilder sql = new StringBuilder(UPDATE_STATUS_TO_READ_BY_IDS_SQL);
            sql.append(generateInClause(messageIds.size()));
            
            PreparedStatement ps = null;
            try {
                ps = conn.prepareStatement(sql.toString());
                ps.setInt(1, Message.STATUS_READ);
                ps.setTimestamp(2, new java.sql.Timestamp(new Date().getTime()));
                ps.setLong(3, receiverId);
                ps.setInt(4, Message.STATUS_UNREAD);
                
                // 设置IN子句的参数
                for (int i = 0; i < messageIds.size(); i++) {
                    ps.setLong(5 + i, messageIds.get(i));
                }
                
                return ps.executeUpdate();
            } finally {
                closeResource(null, ps, null);
            }
        }
    }
    
    @Override
    public List<Message> selectBySenderId(Connection conn, Long senderId, Integer status, 
                                         Integer type, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_SENDER_ID_SQL, senderId, status, status, type, type, limit, offset);
    }
    
    @Override
    public int batchDelete(Connection conn, List<Long> messageIds, Long userId) throws SQLException {
        if (messageIds == null || messageIds.isEmpty()) {
            return 0;
        }
        
        StringBuilder sql = new StringBuilder("UPDATE message SET status = ? WHERE id IN ");
        sql.append(generateInClause(messageIds.size()));
        sql.append(" AND (sender_id = ? OR receiver_id = ?)");
        
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql.toString());
            ps.setInt(1, Message.STATUS_DELETED);
            
            // 设置IN子句的参数
            for (int i = 0; i < messageIds.size(); i++) {
                ps.setLong(2 + i, messageIds.get(i));
            }
            
            ps.setLong(2 + messageIds.size(), userId);
            ps.setLong(3 + messageIds.size(), userId);
            
            return ps.executeUpdate();
        } finally {
            closeResource(null, ps, null);
        }
    }
    
    @Override
    public int sendSystemMessage(Connection conn, Message message) throws SQLException {
        // 系统消息需要发送给所有用户，这里需要先获取所有用户ID，然后批量插入
        // 为了简单起见，这里只实现单条消息的发送，实际应用中可以优化为批量插入
        return insert(conn, message);
    }
    
    @Override
    public List<Message> selectSystemAnnouncements(Connection conn, Integer status, Integer limit, Integer offset) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Message> messages = new ArrayList<>();
        try {
            ps = conn.prepareStatement(SELECT_SYSTEM_ANNOUNCEMENTS_SQL);
            ps.setInt(1, Message.TYPE_SYSTEM);
            ps.setObject(2, status);
            ps.setObject(3, status);
            ps.setInt(4, limit);
            ps.setInt(5, offset);
            rs = ps.executeQuery();
            while (rs.next()) {
                messages.add(mapResultSetToEntity(rs));
            }
            return messages;
        } finally {
            closeResource(null, ps, rs);
        }
    }
    
    protected Message mapResultSetToEntity(ResultSet rs) throws SQLException {
        Message message = new Message();
        message.setId(rs.getLong("id"));
        message.setSenderId(rs.getLong("sender_id"));
        message.setReceiverId(rs.getLong("receiver_id"));
        message.setTitle(rs.getString("title"));
        message.setContent(rs.getString("content"));
        message.setType(rs.getInt("type"));
        message.setStatus(rs.getInt("status"));
        message.setImportant(rs.getBoolean("important"));
        message.setReadTime(rs.getTimestamp("read_time"));
        message.setSenderName(rs.getString("sender_name"));
        message.setReceiverName(rs.getString("receiver_name"));
        message.setCreateTime(rs.getTimestamp("create_time"));
        message.setUpdateTime(rs.getTimestamp("update_time"));
        message.setCreatorId(rs.getLong("creator_id"));
        message.setUpdaterId(rs.getLong("updater_id"));
        message.setDeleted(rs.getInt("deleted"));
        message.setVersion(rs.getInt("version"));
        return message;
    }
    
    protected void setEntityParameters(PreparedStatement ps, Message entity) throws SQLException {
        int index = 1;
        ps.setLong(index++, entity.getSenderId());
        ps.setLong(index++, entity.getReceiverId());
        ps.setString(index++, entity.getTitle());
        ps.setString(index++, entity.getContent());
        ps.setInt(index++, entity.getType());
        ps.setInt(index++, entity.getStatus());
        ps.setBoolean(index++, entity.getImportant());
        ps.setTimestamp(index++, entity.getReadTime() != null ? new java.sql.Timestamp(entity.getReadTime().getTime()) : null);
        ps.setString(index++, entity.getSenderName());
        ps.setString(index++, entity.getReceiverName());
        ps.setTimestamp(index++, entity.getCreateTime() != null ? new java.sql.Timestamp(entity.getCreateTime().getTime()) : null);
        ps.setTimestamp(index++, entity.getUpdateTime() != null ? new java.sql.Timestamp(entity.getUpdateTime().getTime()) : null);
        ps.setLong(index++, entity.getCreatorId());
        ps.setLong(index++, entity.getUpdaterId());
        ps.setInt(index++, entity.getDeleted() != null ? entity.getDeleted() : 0);
        ps.setInt(index++, entity.getVersion() != null ? entity.getVersion() : 1);
    }
    
    protected void setUpdateEntityParameters(PreparedStatement ps, Message entity) throws SQLException {
        int index = 1;
        ps.setLong(index++, entity.getSenderId());
        ps.setLong(index++, entity.getReceiverId());
        ps.setString(index++, entity.getTitle());
        ps.setString(index++, entity.getContent());
        ps.setInt(index++, entity.getType());
        ps.setInt(index++, entity.getStatus());
        ps.setBoolean(index++, entity.getImportant());
        ps.setTimestamp(index++, entity.getReadTime() != null ? new java.sql.Timestamp(entity.getReadTime().getTime()) : null);
        ps.setString(index++, entity.getSenderName());
        ps.setString(index++, entity.getReceiverName());
        ps.setTimestamp(index++, entity.getUpdateTime() != null ? new java.sql.Timestamp(entity.getUpdateTime().getTime()) : null);
        ps.setLong(index++, entity.getUpdaterId());
        ps.setInt(index++, entity.getDeleted() != null ? entity.getDeleted() : 0);
        ps.setInt(index++, entity.getVersion() != null ? (entity.getVersion() + 1) : 1); // Increment version for optimistic locking
        
        // Where clause for ID and current version
        ps.setLong(index++, entity.getId());
        ps.setInt(index++, entity.getVersion() != null ? entity.getVersion() : 1);
    }
    
    protected String getInsertSql() {
        return INSERT_SQL;
    }

    @Override
    public int insert(Connection conn, Message entity) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(INSERT_SQL, PreparedStatement.RETURN_GENERATED_KEYS);
            setEntityParameters(ps, entity);
            int rows = ps.executeUpdate();
            
            // 获取自增ID并设置到实体中
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                entity.setId(rs.getLong(1));
            }
            return rows;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    @Override
    public int update(Connection conn, Message entity) throws SQLException {
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(UPDATE_SQL);
            setUpdateEntityParameters(ps, entity);
            return ps.executeUpdate();
        } finally {
            closeResource(null, ps, null);
        }
    }

    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        return update(conn, DELETE_SQL, id);
    }

    @Override
    public Message selectById(Connection conn, Long id) throws SQLException {
        List<Message> list = query(conn, SELECT_BY_ID_SQL, id);
        return list != null && !list.isEmpty() ? list.get(0) : null;
    }

    @Override
    public List<Message> selectAll(Connection conn) throws SQLException {
        // 这里可以根据需要实现查询所有消息的逻辑
        // 暂时返回空列表，因为可能不需要这个功能
        return new ArrayList<>();
    }

    protected String getUpdateSql() {
        return UPDATE_SQL;
    }
    
    protected String getDeleteSql() {
        return DELETE_SQL;
    }
    
    protected String getSelectByIdSql() {
        return SELECT_BY_ID_SQL;
    }
    
    /**
     * 生成IN子句
     * @param size IN子句的参数数量
     * @return IN子句字符串
     */
    private String generateInClause(int size) {
        if (size <= 0) {
            return "()";
        }
        
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < size; i++) {
            sb.append("?");
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        sb.append(")");
        return sb.toString();
    }
}