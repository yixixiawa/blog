package com.example.demo.Bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@TableName(value = "tag")
@Schema(description = "标签实体类")
public class TagName
{
    @TableId(value = "tag_id", type = IdType.AUTO)
    @Schema(description = "标签ID", example = "1")
    private Integer tagId;
    
    @Schema(description = "标签名称", example = "Java")
    private String tagName;
    
    @Schema(description = "标签别名", example = "java-programming")
    private String tagAlias;
    
    @Schema(description = "标签描述", example = "Java编程相关文章")
    private String description;
    
    @Schema(description = "创建时间", example = "2023-01-01 12:00:00")
    private String createTime;
    
    @Schema(description = "更新时间", example = "2023-01-02 14:30:00")
    private String updateTime;
    
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;
    
    @Schema(description = "标签图标", example = "icon-java")
    private String icon;
    
    @Schema(description = "标签颜色", example = "#f56c6c")
    private String color;
    
    @Schema(description = "显示顺序", example = "1")
    private Integer displayOrder;
}
