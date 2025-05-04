package com.example.demo.Bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@TableName(value = "content")
@Schema(description = "博客内容实体类")
public class Content {
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "内容ID", example = "1")
    private Long id;

    @Schema(description = "创建时间", example = "2025-03-01 12:00:00")
    private String createTime;

    @Schema(description = "更新时间", example = "2025-03-02 14:30:00")
    private String updateTime;

    @Schema(description = "博客内容", example = "这是一篇博客的内容...")
    private String content;

    @Schema(description = "博客标题", example = "我的第一篇博客")
    private String title;

    @Schema(description = "浏览次数", example = "100")
    private Integer viewCount;

    @Schema(description = "点赞数", example = "50")
    private Integer likeCount;

    @Schema(description = "评论数", example = "20")
    private Integer commentCount;

    @Schema(description = "用户ID", example = "1")
    private Integer userId;

    @Schema(description = "内容简介", example = "这是一篇关于Java的博客")
    private String briefIntroduction;

    @Schema(description = "文章状态", example = "published")
    private String status;

    @Schema(description = "是否置顶", example = "false")
    private Boolean isTop;
    
    @Schema(description = "缩略图URL", example = "https://example.com/image.jpg")
    private String thumbnailUrl;
    
    @Schema(description = "封面图URL", example = "https://example.com/cover.jpg")
    private String coverImageUrl;
}
