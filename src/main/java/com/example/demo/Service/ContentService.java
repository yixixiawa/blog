package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Bean.Content;
import com.example.demo.DTO.ContentDTO;
import java.util.List;

public interface ContentService extends IService<Content> {
    List<ContentDTO> listWithAuthor();
}