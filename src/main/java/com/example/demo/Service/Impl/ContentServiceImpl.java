package com.example.demo.Service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Bean.Content;
import com.example.demo.DTO.ContentDTO;
import com.example.demo.Mapper.ContentMapper;
import com.example.demo.Service.ContentService;
import com.example.demo.Service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContentServiceImpl extends ServiceImpl<ContentMapper, Content> implements ContentService {

    @Autowired
    private ContentMapper contentMapper;

    @Autowired
    private UserService userService;

    @Override
    public List<ContentDTO> listWithAuthor() {
        List<Content> contents = this.list();
        return contents.stream().map(content -> {
            ContentDTO dto = new ContentDTO();
            BeanUtils.copyProperties(content, dto);
            String username = userService.getById(content.getUserId()).getUsername();
            dto.setAuthorName(username);
            return dto;
        }).collect(Collectors.toList());
    }
}