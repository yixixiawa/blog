package com.example.demo.DTO;

import lombok.Data;

@Data
public class ContentDTO {
    private Integer id;
    private String authorName;  // 作者用户名
    private String createTime;
    private String updateTime;
    private String content;
    private String title;
    private int viewCount;
    private Integer userId;
}