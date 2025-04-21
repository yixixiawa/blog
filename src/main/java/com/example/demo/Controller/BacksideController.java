package com.example.demo.Controller;

import com.example.demo.response.Enum.ContentStatusCode;
import com.example.demo.response.Result;
import com.example.demo.Bean.Content;
import com.example.demo.Service.ContentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collections;

@CrossOrigin
@RestController
@Tag(name = "后台管理页面", description = "后台管理页面")
@RequestMapping("/backside")
public class BacksideController {

    @Autowired
    private ContentService contentService;

    @SuppressWarnings("rawtypes")
    @GetMapping("/datacontent")
    public Result getData() {
        return Result.success(contentService.list());
    }

    @SuppressWarnings("rawtypes")
    @PostMapping("/insertcontent")
    public Result insertData(@RequestBody Content content) {
        LocalDateTime now = LocalDateTime.now();
        content.setCreateTime(String.valueOf(now));
        content.setUpdateTime(String.valueOf(now));
        content.setUserId(1);
        boolean result = contentService.save(content);
        return result 
            ? Result.of(ContentStatusCode.SUCCESS)
            : Result.of(ContentStatusCode.ERROR);
    }

    @SuppressWarnings("rawtypes")
    @PostMapping("/update")
    public Result updateData(@RequestBody Content content) {
        LocalDateTime now = LocalDateTime.now();
        content.setUpdateTime(String.valueOf(now));
        content.setUserId(1);
        return Result.success("更新成功", contentService.updateById(content));
    }

    @GetMapping("/gettag")
    @SuppressWarnings("rawtypes")
    public Result getTag() {
        return Result.success(Collections.emptyList());
    }
}