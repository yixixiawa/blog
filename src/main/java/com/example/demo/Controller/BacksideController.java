package com.example.demo.Controller;

import com.example.demo.response.Enum.ContentStatusCode;
import com.example.demo.response.Enum.GeneralStatusCode;
import com.example.demo.response.Result;
import com.example.demo.Bean.Content;
import com.example.demo.Service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collections;

@CrossOrigin
@RestController
@Tag(name = "后台管理页面", description = "后台管理页面")
@RequestMapping("/backside")
@SecurityRequirement(name = "bearerAuth")
public class BacksideController {

    @Autowired
    private ContentService contentService;

    @SuppressWarnings("rawtypes")
    @PostMapping("/dataContent")
    @Operation(summary = "获取所有文章", description = "获取系统中所有文章")
    public Result getData() {
        if(contentService == null){
            return Result.of(ContentStatusCode.ERROR_NOT_NULL);
        }
        // 返回统一的成功格式，确保data字段包含文章列表
        return Result.of(ContentStatusCode.SUCCESS, contentService.list());
    }

    @SuppressWarnings("rawtypes")
    @PostMapping("/insertContent")
    @Operation(summary = "添加文章", description = "添加新文章")
    public Result insertData(@RequestBody Content content) {
        LocalDateTime now = LocalDateTime.now();
        content.setCreateTime(String.valueOf(now));
        content.setUpdateTime(String.valueOf(now));
        // 从认证信息中获取当前用户ID
        // 如果使用了Spring Security，可以通过SecurityContextHolder获取
        content.setUserId(1); // 临时固定值，实际应该从认证信息中获取
        boolean result = contentService.save(content);
        return result ? Result.of(ContentStatusCode.SUCCESS) : Result.of(ContentStatusCode.ERROR_NOT_PERMISSION);
    }

    @SuppressWarnings("rawtypes")
    @PutMapping("/updateContent")
    @Operation(summary = "更新文章", description = "更新现有文章")
    public Result updateData(@RequestBody Content content) {
        LocalDateTime now = LocalDateTime.now();
        content.setUpdateTime(String.valueOf(now));
        content.setUserId(1); // 临时固定值，实际应该从认证信息中获取
        boolean result = contentService.updateById(content);
        return result ? 
            Result.success("更新成功", true) : 
            Result.of(ContentStatusCode.ERROR, false);
    }

    @DeleteMapping("/deleteContent/{id}")
    @SuppressWarnings("rawtypes")
    @Operation(summary = "删除文章", description = "删除指定ID的文章")
    public Result deleteContent(@PathVariable Long id) {
        boolean result = contentService.removeById(id);
        return result ? 
            Result.of(ContentStatusCode.SUCCESS, true) : 
            Result.of(ContentStatusCode.ERROR, false);
    }

    @GetMapping("/getAllTag")
    @SuppressWarnings("rawtypes")
    @Operation(summary = "获取标签", description = "获取所有可用标签")
    public Result getTag() {
        if(contentService == null){
            return Result.of(ContentStatusCode.ERROR_NOT_NULL);
        }
        return Result.of(GeneralStatusCode.SUCCESS, contentService.list());
    }
}