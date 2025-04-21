package com.example.demo.Service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Mapper.ContentMapper;
import com.example.demo.Service.ContentService;
import com.example.demo.Bean.Content;

import org.springframework.stereotype.Service;


@Service
public class ContentServiceImpl extends ServiceImpl<ContentMapper, Content> implements ContentService {

}