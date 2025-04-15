package com.example.demo.Service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Bean.TagName;
import com.example.demo.Mapper.TagMapper;
import com.example.demo.Service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, TagName> implements TagService{

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private TagService tagService;

}
