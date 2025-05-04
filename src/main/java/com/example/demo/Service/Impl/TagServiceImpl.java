package com.example.demo.Service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Mapper.TagMapper;
import com.example.demo.Service.TagService;
import com.example.demo.Bean.TagName;

import org.springframework.stereotype.Service;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, TagName> implements TagService {

    @Override
    public TagName getByName(String tagName) {
        if (tagName == null || tagName.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<TagName> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TagName::getTagName, tagName);
        
        return getOne(queryWrapper);
    }
}
