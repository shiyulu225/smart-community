package com.smartcommunity.service;

import com.smartcommunity.model.Comment;
import java.util.List;
import java.sql.SQLException;

/**
 * 评论服务接口
 */
public interface CommentService {
    /**
     * 添加评论
     * @param comment 评论对象
     * @return 添加结果
     * @throws SQLException SQLException
     */
    boolean addComment(Comment comment) throws SQLException;
    
    /**
     * 删除评论
     * @param id 评论ID
     * @return 删除结果
     * @throws SQLException SQLException
     */
    boolean deleteComment(Long id) throws SQLException;
    
    /**
     * 根据ID获取评论
     * @param id 评论ID
     * @return 评论对象
     * @throws SQLException SQLException
     */
    Comment getCommentById(Long id) throws SQLException;
    
    /**
     * 根据动态ID分页获取评论列表
     * @param momentId 动态ID
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 评论列表
     */
    List<Comment> getCommentsByMomentId(Long momentId, int start, int pageSize);
    
    /**
     * 根据父评论ID获取回复列表
     * @param parentId 父评论ID
     * @return 回复列表
     */
    List<Comment> getRepliesByParentId(Long parentId);
    
    /**
     * 获取动态的评论数
     * @param momentId 动态ID
     * @return 评论数
     */
    long getCommentCount(Long momentId);
}