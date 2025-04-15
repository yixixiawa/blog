package com.example.demo.Controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.Bean.Content;
import com.example.demo.Bean.TagName;
import com.example.demo.Service.ContentService;
import com.example.demo.Service.TagService;
import com.example.demo.response.Enum.ContentStatusCode;
import com.example.demo.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
        List<Object> contents = contentService.listObjs();
        if(contents == null || contents.isEmpty()){
            return Result.of(ContentStatusCode.ERROR_NOT_NULL);
        }
        return Result.of(ContentStatusCode.SUCCESS, contents);
    }

    @Tag(name = "获取标签", description = "获取标签")
@PostMapping("/gettag")
@Operation(summary = "获取所有标签", description = "获取系统中所有的标签信息")
@SuppressWarnings("rawtypes")
    public Result getTag() {
    // 使用 lambdaQuery 创建查询条件
    LambdaQueryWrapper<TagName> queryWrapper = new LambdaQueryWrapper<>();

    // 可以添加筛选条件，例如：只获取某些特定标签
    // queryWrapper.eq(TagName::getTagAlias, "热门");
    // 或者按标签名称排序
    queryWrapper.orderByAsc(TagName::getTagId);

    // 使用 listObjs 方法，将结果转换为我们需要的格式
    List<Map<String, Object>> tags = tagService.listObjs(queryWrapper, obj -> {
        TagName tag = (TagName) obj;
        Map<String, Object> map = new HashMap<>();
        map.put("id", tag.getTagId());
        map.put("name", tag.getTagName());
        map.put("alias", tag.getTagAlias());
        return map;
    });

    if (tags.isEmpty()) {
        return Result.of(ContentStatusCode.ERROR_NOT_NULL);
    }

    return Result.of(ContentStatusCode.SUCCESS, tags);
}

    @Tag(name = "获取标签", description = "获取标签")
    @PostMapping("/gettag")
    @Operation(summary = "获取所有标签", description = "获取系统中所有的标签信息")
    @SuppressWarnings("rawtypes")
    public Result getTagName(){
        List<Tag> tags = tagService.listObjs();
        if (tags == null || tags.isEmpty()) {
            return Result.of(ContentStatusCode.ERROR_NOT_NULL);
        }
        return Result.of(ContentStatusCode.SUCCESS, tags);
    }
}