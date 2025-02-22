package com.example.demo.Bean;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "content_tag")
public class tag
{
    @TableId(value = "tag_id")
    private int tagId;
    private String tagName;
    private String tagAlias;
}
