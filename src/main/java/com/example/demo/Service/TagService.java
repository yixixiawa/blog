package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Bean.TagName;

public interface TagService extends IService<TagName> {
    
    /**
     * 根据标签名获取标签
     * @param tagName 标签名
     * @return 标签对象
     */
    TagName getByName(String tagName);
}
