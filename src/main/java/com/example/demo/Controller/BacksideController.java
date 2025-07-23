package com.example.demo.Controller;

import com.example.demo.response.Enum.ContentStatusCode;
import com.example.demo.response.Enum.GeneralStatusCode;
import com.example.demo.response.Result;
import com.example.demo.Bean.Content;
import com.example.demo.Service.ContentService;
import com.example.demo.Service.ContentTagService;
import com.example.demo.Service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@Tag(name = "后台管理页面", description = "后台管理页面")
@RequestMapping("/backside")
@SecurityRequirement(name = "bearerAuth")
public class BacksideController {

    @Autowired
    private ContentService contentService;

    @Autowired
    private TagService tagService;

    @Autowired
    private ContentTagService contentTagService;

    @SuppressWarnings("rawtypes")
    @PostMapping("/dataContent")
    @Operation(summary = "获取所有文章", description = "获取系统中所有文章")
    public Result getData() {
        if (contentService == null) {
            return Result.of(ContentStatusCode.PARAM_ERROR);
        }
        return Result.of(ContentStatusCode.SUCCESS, contentService.list());
    }

    @SuppressWarnings("rawtypes")
    @PostMapping("/insertContent")
    @Operation(summary = "添加文章", description = "添加新文章")
    public Result insertData(@RequestBody Map<String, Object> requestBody) {
        try {
            Content content = extractContentFromRequest(requestBody);
            List<Integer> tagIds = extractTagIdsFromRequest(requestBody);

            LocalDateTime now = LocalDateTime.now();
            content.setCreateTime(String.valueOf(now));
            content.setUpdateTime(String.valueOf(now));
            content.setUserId(1);

            boolean result = contentService.save(content);

            if (result && tagIds != null && !tagIds.isEmpty()) {
                contentTagService.addContentTags(content.getId(), tagIds);
            }

            return result ? Result.of(ContentStatusCode.SUCCESS, content)
                    : Result.of(ContentStatusCode.UNAUTHORIZED);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.of(ContentStatusCode.INTERNAL_ERROR);
        }
    }

    @SuppressWarnings("rawtypes")
    @PutMapping("/updateContent")
    @Operation(summary = "更新文章", description = "更新现有文章")
    public Result updateData(@RequestBody Map<String, Object> requestBody) {
        try {
            Content content = extractContentFromRequest(requestBody);
            List<Integer> tagIds = extractTagIdsFromRequest(requestBody);

            LocalDateTime now = LocalDateTime.now();
            content.setUpdateTime(String.valueOf(now));
            content.setUserId(1);

            boolean result = contentService.updateById(content);

            if (result && tagIds != null) {
                contentTagService.updateContentTags(content.getId(), tagIds);
            }

            return result ? Result.success("更新成功", content) : Result.of(ContentStatusCode.INTERNAL_ERROR, false);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.of(ContentStatusCode.INTERNAL_ERROR);
        }
    }

    @DeleteMapping("/deleteContent/{id}")
    @SuppressWarnings("rawtypes")
    @Operation(summary = "删除文章", description = "删除指定ID的文章")
    public Result deleteContent(@PathVariable Long id) {
        boolean result = contentService.removeById(id);
        return result ? Result.of(ContentStatusCode.SUCCESS, true) : Result.of(ContentStatusCode.INTERNAL_ERROR, false);
    }

    @GetMapping("/getAllTag")
    @SuppressWarnings("rawtypes")
    @Operation(summary = "获取标签", description = "获取所有可用标签")
    public Result getTag() {
        if (contentService == null) {
            return Result.of(ContentStatusCode.PARAM_ERROR);
        }
        return Result.of(GeneralStatusCode.SUCCESS, contentService.list());
    }

    @GetMapping("/getContentTags/{contentId}")
    @Operation(summary = "获取文章标签", description = "获取指定文章的标签")
    public Result<Map<String, Object>> getContentTags(@PathVariable Long contentId) {
        try {
            Content content = contentService.getById(contentId);
            if (content == null) {
                return Result.of(ContentStatusCode.NOT_FOUND);
            }
            List<Integer> tagIds = contentTagService.getTagIdsByContentId(contentId);
            List<Map<String, Object>> tags = tagService.listByIds(tagIds)
                    .stream()
                    .map(tag -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", tag.getTagId());
                        map.put("name", tag.getTagName());
                        map.put("alias", tag.getTagAlias());
                        map.put("color", tag.getColor());
                        return map;
                    })
                    .toList();

            Map<String, Object> result = new HashMap<>();
            result.put("content", content);
            result.put("tags", tags);

            return Result.of(ContentStatusCode.SUCCESS, result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.of(ContentStatusCode.INTERNAL_ERROR);
        }
    }

    private Content extractContentFromRequest(Map<String, Object> requestBody) {
        Content content = new Content();

        if (requestBody.containsKey("id") && requestBody.get("id") != null) {
            String idStr = String.valueOf(requestBody.get("id"));
            content.setId(Long.valueOf(idStr));
        }

        if (requestBody.containsKey("title") && requestBody.get("title") != null) {
            content.setTitle((String) requestBody.get("title"));
        }

        if (requestBody.containsKey("content") && requestBody.get("content") != null) {
            content.setContent((String) requestBody.get("content"));
        }

        if (requestBody.containsKey("briefIntroduction") && requestBody.get("briefIntroduction") != null) {
            content.setBriefIntroduction((String) requestBody.get("briefIntroduction"));
        }

        if (requestBody.containsKey("status") && requestBody.get("status") != null) {
            content.setStatus((String) requestBody.get("status"));
        }

        if (requestBody.containsKey("isTop") && requestBody.get("isTop") != null) {
            content.setIsTop((Boolean) requestBody.get("isTop"));
        }

        if (requestBody.containsKey("thumbnailUrl") && requestBody.get("thumbnailUrl") != null) {
            content.setThumbnailUrl((String) requestBody.get("thumbnailUrl"));
        }

        if (requestBody.containsKey("coverImageUrl") && requestBody.get("coverImageUrl") != null) {
            content.setCoverImageUrl((String) requestBody.get("coverImageUrl"));
            System.out.println();
        }

        return content;
    }

    @SuppressWarnings("unchecked")
    private List<Integer> extractTagIdsFromRequest(Map<String, Object> requestBody) {
        if (requestBody.containsKey("tagIds")) {
            return (List<Integer>) requestBody.get("tagIds");
        }
        return null;
    }
}