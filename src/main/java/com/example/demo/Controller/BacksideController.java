package com.example.demo.Controller;

import com.example.demo.Bean.Content;
import com.example.demo.Bean.Result;
import com.example.demo.Service.ContentService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.ibatis.annotations.Update;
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
    @GetMapping("/data")
    public Result getData() {
        return Result.success(contentService.listObjs());
    }

//    @SuppressWarnings("rawtypes")
//    @GetMapping("/insert")
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "200" ,description="获取到了数据" , content = {@io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = Result.class))}),
//            @ApiResponse(responseCode = "401" ,description = "没获取到用户的登录数据", content = {@io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = Result.class))})
//    })
//    public Result insertData(@RequestBody Content content) {
//        return Result.success("插入成功", contentService.saveBatch(Collections.singletonList(content)));
//    }

    @SuppressWarnings("rawtypes")
    @PostMapping("/insert")
    public Result insertData(@RequestBody Content content) {
        LocalDateTime now = LocalDateTime.now();
        content.setCreateTime(String.valueOf(now));
        content.setUpdateTime(String.valueOf(now));
        content.setUserId(1);
        return Result.success("插入成功", contentService.saveBatch(Collections.singletonList(content)));
    }

    @SuppressWarnings("rawtypes")
    @PostMapping("/update")
    public Result updateData(@RequestBody Content content) {
        LocalDateTime now = LocalDateTime.now();
        content.setUpdateTime(String.valueOf(now));
        content.setUserId(1);
        return Result.success("更新成功", contentService.updateById(content));
    }
}