package com.example.demo.response.Bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@TableName("comment")
@Schema(description = "评论实体类")
public class Comment {
    
    @TableId(value = "comment_id", type = IdType.AUTO)
    @Schema(description = "评论ID", example = "1")
    private Long commentId;
    
    @Schema(description = "文章ID", example = "1")
    private Long contentId;
    
    @Schema(description = "用户ID", example = "1")
    private Integer userId;
    
    @Schema(description = "父评论ID", example = "0")
    private Long parentId;
    
    @Schema(description = "评论内容", example = "这是一条评论")
    private String content;
    
    @Schema(description = "创建时间", example = "2023-05-01 12:00:00")
    private String createTime;
    
    @Schema(description = "更新时间", example = "2023-05-01 12:00:00")
    private String updateTime;
    
    @Schema(description = "评论状态", example = "approved")
    private String status;
}
