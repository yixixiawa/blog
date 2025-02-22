package com.example.demo.Bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "content")
public class Content {
    @TableId(value = "id", type = IdType.AUTO )
    private int contentId;
    private String createTime;
    private String updateTime;
    private String content;
    private String title;
    private int viewCount;

}
