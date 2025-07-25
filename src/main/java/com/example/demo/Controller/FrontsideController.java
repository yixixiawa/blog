package com.example.demo.Controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.Service.ContentService;
import com.example.demo.Service.TagService;
import com.example.demo.response.Enum.ContentStatusCode;
import com.example.demo.response.Result;
import com.example.demo.Bean.Content;
import com.example.demo.Bean.TagName;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@Tag(name = "前端展示的数据", description = "前端展示的数据")
public class FrontsideController {

    @Autowired
    private ContentService contentService;

    @Autowired
    private TagService tagService;

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })

    @Tag(name = "获取数据", description = "获取数据")
    @PostMapping("/getdata")
    @SuppressWarnings("rawtypes")
    public Result getdata() {
        List<Content> contents = contentService.list();
        if (contents == null || contents.isEmpty()) {
            return Result.of(ContentStatusCode.NOT_FOUND);
        }
        return Result.of(ContentStatusCode.SUCCESS, contents);
    }

    @Tag(name = "获取标签", description = "获取标签")
    @PostMapping("/getAllTag")
    @Operation(summary = "获取所有标签", description = "获取系统中所有的标签信息")
    @SuppressWarnings("rawtypes")
    public Result getAllTag() {
        LambdaQueryWrapper<TagName> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(TagName::getTagId);
        List<TagName> tagList = tagService.list(queryWrapper);
        if (tagList.isEmpty()) {
            return Result.of(ContentStatusCode.NOT_FOUND);
        }

        List<Map<String, Object>> tags = new java.util.ArrayList<>();
        for (TagName tag : tagList) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", tag.getTagId());
            map.put("name", tag.getTagName());
            map.put("alias", tag.getTagAlias());
            tags.add(map);
        }
        return Result.of(ContentStatusCode.SUCCESS, tags);
    }

    @Tag(name = "获取标签", description = "获取标签")
    @PostMapping("/getTagNameContent")
    @Operation(summary = "获取标签对应名称", description = "获取标签对应名称")
    @SuppressWarnings("rawtypes")
    public Result getTagNameContent(@RequestParam String tagName) { // 添加参数接收
        LambdaQueryWrapper<TagName> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TagName::getTagName, tagName);
        List<TagName> tags = tagService.list(queryWrapper);
        if (tags == null || tags.isEmpty()) {
            return Result.of(ContentStatusCode.NOT_FOUND);
        }
        return Result.of(ContentStatusCode.SUCCESS, tags);
    }
}