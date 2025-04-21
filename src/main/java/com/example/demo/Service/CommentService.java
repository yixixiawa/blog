package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Bean.Comment;

import java.util.List;
import java.util.Map;

public interface CommentService extends IService<Comment> {

    /**
     * 添加评论
     * @param comment 评论信息
     * @return 是否成功
     */
    boolean addComment(Comment comment);
    
    /**
     * 获取文章评论列表（包含回复）
     * @param contentId 文章ID
     * @return 评论树
     */
    List<Map<String, Object>> getCommentTreeByContentId(Long contentId);
    
    /**
     * 获取文章评论数
     * @param contentId 文章ID
     * @return 评论数
     */
    int getCommentCount(Long contentId);
    
    /**
     * 审核评论
     * @param commentId 评论ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateCommentStatus(Long commentId, String status);
    
    /**
     * 删除评论（以及其所有回复）
     * @param commentId 评论ID
     * @return 是否成功
     */
    boolean deleteComment(Long commentId);
}
