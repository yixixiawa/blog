package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Bean.TagName;

public interface TagService extends IService<TagName> {

    TagName getByName(String tagName);
}
