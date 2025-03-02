package com.example.demo.Controller;

import com.example.demo.Bean.Content;
import com.example.demo.Bean.Result;
import com.example.demo.Service.ContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/content")
public class ContentController {

    @Autowired
    private ContentService contentService;
    // 获取数据接口
    @GetMapping("/getData")

    public Result getData(){
        return Result.success(contentService.listObjs());
    }
    // 插入数据接口
    @PostMapping("/postData")

    public Result postData(@RequestBody Content content){
//       在添加文章时，需要获取用户名ID

        return Result.success(contentService.save(content));
    }
}