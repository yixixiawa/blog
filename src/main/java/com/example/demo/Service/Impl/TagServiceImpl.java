package com.example.demo.Service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Mapper.TagMapper;
import com.example.demo.Service.TagService;
import com.example.demo.Bean.TagName;

import org.springframework.stereotype.Service;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, TagName> implements TagService{

}
