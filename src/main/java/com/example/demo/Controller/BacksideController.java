package com.example.demo.Controller;

import com.example.demo.Bean.Content;
import com.example.demo.Bean.Result;
import com.example.demo.Service.ContentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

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

    @SuppressWarnings("rawtypes")
    @GetMapping("/insert")
    public Result insertData(@RequestBody Content content) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        return Result.success(contentService.saveBatch(Collections.singletonList(content)));
    }
}