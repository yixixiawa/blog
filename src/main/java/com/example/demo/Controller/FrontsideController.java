package com.example.demo.Controller;

import com.example.demo.response.Result;
import com.example.demo.Service.ContentService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
@Tag(name = "前端展示的数据", description = "前端展示的数据")
public class FrontsideController {

    @Autowired
    private ContentService contentService;

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @Tag(name = "获取数据", description = "获取数据")
    @PostMapping("/getdata")
    @SuppressWarnings("rawtypes")
    public Result getdata() {
        return Result.success(contentService.list());
    }
}