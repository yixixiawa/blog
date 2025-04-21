package com.example.demo.Service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Mapper.CommentMapper;
import com.example.demo.Service.CommentService;
import com.example.demo.Service.ContentService;
import com.example.demo.Service.UserService;
import com.example.demo.Bean.Comment;
import com.example.demo.Bean.Content;
import com.example.demo.Bean.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private ContentService contentService;
    
    @Autowired
    private UserService userService;

    @Override
    @Transactional
    public boolean addComment(Comment comment) {
        // 设置创建时间
        LocalDateTime now = LocalDateTime.now();
        comment.setCreateTime(now.format(DATE_FORMATTER));
        comment.setUpdateTime(now.format(DATE_FORMATTER));
        
        // 设置状态为待审核
        comment.setStatus("pending");
        
        // 保存评论
        boolean saved = this.save(comment);
        
        if (saved) {
            // 更新文章评论数
            Content content = contentService.getById(comment.getContentId());
            if (content != null) {
                content.setCommentCount(content.getCommentCount() + 1);
                contentService.updateById(content);
            }
        }
        
        return saved;
    }

    @Override
    public List<Map<String, Object>> getCommentTreeByContentId(Long contentId) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 获取顶层评论
        List<Comment> topComments = commentMapper.getTopLevelCommentsByContentId(contentId);
        
        for (Comment comment : topComments) {
            Map<String, Object> commentMap = commentToMap(comment);
            
            // 获取评论的回复
            List<Map<String, Object>> replies = new ArrayList<>();
            List<Comment> replyList = commentMapper.getRepliesByParentId(comment.getCommentId());
            
            for (Comment reply : replyList) {
                replies.add(commentToMap(reply));
            }
            
            commentMap.put("replies", replies);
            result.add(commentMap);
        }
        
        return result;
    }

    @Override
    public int getCommentCount(Long contentId) {
        return commentMapper.getCommentCountByContentId(contentId);
    }

    @Override
    @Transactional
    public boolean updateCommentStatus(Long commentId, String status) {
        Comment comment = this.getById(commentId);
        if (comment == null) {
            return false;
        }
        
        comment.setStatus(status);
        comment.setUpdateTime(LocalDateTime.now().format(DATE_FORMATTER));
        
        return this.updateById(comment);
    }

    @Override
    @Transactional
    public boolean deleteComment(Long commentId) {
        // 先删除所有回复
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getParentId, commentId);
        this.remove(queryWrapper);
        
        // 再删除评论本身
        return this.removeById(commentId);
    }
    
    // 辅助方法：将Comment对象转换为Map（添加用户信息）
    private Map<String, Object> commentToMap(Comment comment) {
        Map<String, Object> result = new HashMap<>();
        
        result.put("commentId", comment.getCommentId());
        result.put("contentId", comment.getContentId());
        result.put("content", comment.getContent());
        result.put("createTime", comment.getCreateTime());
        
        // 获取用户信息
        User user = userService.getById(comment.getUserId());
        if (user != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("userId", user.getUserId());
            userInfo.put("username", user.getUsername());
            userInfo.put("avatar", user.getAvatar());
            result.put("user", userInfo);
        }
        
        return result;
    }
}
