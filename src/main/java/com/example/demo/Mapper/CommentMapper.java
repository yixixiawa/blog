package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.Bean.Comment;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 获取文章的评论数
     * @param contentId 文章ID
     * @return 评论数
     */
    @Select("SELECT COUNT(*) FROM comment WHERE content_id = #{contentId} AND status = 'approved'")
    int getCommentCountByContentId(@Param("contentId") Long contentId);
    
    /**
     * 获取文章的评论列表 (只获取顶层评论)
     * @param contentId 文章ID
     * @return 评论列表
     */
    @Select("SELECT * FROM comment WHERE content_id = #{contentId} AND parent_id IS NULL AND status = 'approved' ORDER BY create_time DESC")
    List<Comment> getTopLevelCommentsByContentId(@Param("contentId") Long contentId);
    
    /**
     * 获取评论的回复列表
     * @param parentId 父评论ID
     * @return 回复列表
     */
    @Select("SELECT * FROM comment WHERE parent_id = #{parentId} AND status = 'approved' ORDER BY create_time ASC")
    List<Comment> getRepliesByParentId(@Param("parentId") Long parentId);
}
