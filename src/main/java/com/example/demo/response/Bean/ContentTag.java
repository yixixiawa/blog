package com.example.demo.response.Bean;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@TableName("content_tag")
@Schema(description = "文章标签关联实体类")
public class ContentTag {
    
    @Schema(description = "文章ID", example = "1", required = true)
    private Long contentId;
    
    @Schema(description = "标签ID", example = "1", required = true)
    private Integer tagId;
    
    @Schema(description = "创建时间", example = "2023-01-01 12:00:00")
    private String createTime;
}
