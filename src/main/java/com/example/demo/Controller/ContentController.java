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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/content")
@Tag(name = "文章管理", description = "文章相关的CRUD操作接口")
public class ContentController {

    private static final Logger logger = LoggerFactory.getLogger(ContentController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ContentService contentService;

    @Autowired
    private TagService tagService;

    @Autowired
    private ContentTagService contentTagService;

    @GetMapping
    @Operation(summary = "获取所有文章", description = "获取系统中所有文章")
    public Result<List<Content>> getAllContents() {
        try {
            List<Content> contents = contentService.list();
            if (contents == null || contents.isEmpty()) {
                return Result.of(ContentStatusCode.NOT_FOUND);
            }
            return Result.of(ContentStatusCode.SUCCESS, contents);
        } catch (Exception e) {
            logger.error("获取所有文章时发生错误: {}", e.getMessage());
            return Result.of(GeneralStatusCode.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取文章", description = "根据文章ID获取单篇文章详情")
    public Result<Content> getContentById(@PathVariable Long id) {
        try {
            Content content = contentService.getById(id);
            if (content == null) {
                return Result.of(ContentStatusCode.NOT_FOUND);
            }
            return Result.of(ContentStatusCode.SUCCESS, content);
        } catch (Exception e) {
            logger.error("获取文章详情时发生错误: {}", e.getMessage());
            return Result.of(GeneralStatusCode.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    @Operation(summary = "添加文章", description = "添加新文章")
    @SecurityRequirement(name = "bearerAuth")
    public Result<Content> createContent(@RequestBody Map<String, Object> requestBody) {
        try {
            logger.info("接收到创建文章请求: {}", requestBody);

            // 输入验证
            if (requestBody == null || !requestBody.containsKey("title") || !requestBody.containsKey("content")) {
                logger.warn("参数验证失败 - 缺少必要字段: requestBody={}", requestBody != null ? "存在但缺少字段" : "为空");
                return Result.of(ContentStatusCode.PARAM_ERROR);
            }

            Content content = extractContentFromRequest(requestBody);
            List<Integer> tagIds = extractTagIdsFromRequest(requestBody);

            logger.info("解析后的文章对象: title={}, content长度={}, tagIds={}",
                    content.getTitle(),
                    content.getContent() != null ? content.getContent().length() : 0,
                    tagIds);

            // 验证标签ID是否存在
            if (tagIds != null && !tagIds.isEmpty()) {
                for (Integer tagId : tagIds) {
                    if (tagService.getById(tagId) == null) {
                        logger.warn("标签ID验证失败: {}", tagId);
                        return Result.of(ContentStatusCode.PARAM_ERROR);
                    }
                }
            }

            // 不手动设置create_time和update_time，让数据库自动处理
            content.setUserId(1);

            logger.info("准备保存文章到数据库: {}", content);
            boolean result = contentService.save(content);

            if (result && tagIds != null && !tagIds.isEmpty()) {
                logger.info("保存文章成功，开始添加标签关联: contentId={}, tagIds={}", content.getId(), tagIds);
                contentTagService.addContentTags(content.getId(), tagIds);
            }

            logger.info("文章创建完成: result={}, contentId={}", result, content.getId());
            return result ? Result.of(ContentStatusCode.SUCCESS, content)
                    : Result.of(ContentStatusCode.INTERNAL_ERROR);
        } catch (Exception e) {
            logger.error("添加文章时发生错误: ", e);
            logger.error("错误详情: message={}, cause={}", e.getMessage(), e.getCause());
            return Result.of(ContentStatusCode.INTERNAL_ERROR);
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新文章", description = "更新现有文章")
    @SecurityRequirement(name = "bearerAuth")
    public Result<Content> updateContent(@PathVariable Long id, @RequestBody Map<String, Object> requestBody) {
        try {
            // 检查文章是否存在
            Content existingContent = contentService.getById(id);
            if (existingContent == null) {
                return Result.of(ContentStatusCode.NOT_FOUND);
            }

            Content content = extractContentFromRequest(requestBody);
            List<Integer> tagIds = extractTagIdsFromRequest(requestBody);

            // 验证标签ID是否存在
            if (tagIds != null && !tagIds.isEmpty()) {
                for (Integer tagId : tagIds) {
                    if (tagService.getById(tagId) == null) {
                        return Result.of(ContentStatusCode.PARAM_ERROR);
                    }
                }
            }

            content.setId(id);
            content.setUpdateTime(LocalDateTime.now().format(DATE_FORMATTER));
            // 保留原有的创建时间和用户ID
            content.setCreateTime(existingContent.getCreateTime());
            content.setUserId(existingContent.getUserId());

            boolean result = contentService.updateById(content);

            if (result && tagIds != null) {
                contentTagService.updateContentTags(content.getId(), tagIds);
            }

            return result ? Result.of(ContentStatusCode.SUCCESS, content)
                    : Result.of(ContentStatusCode.INTERNAL_ERROR);
        } catch (Exception e) {
            logger.error("更新文章时发生错误: {}", e.getMessage());
            return Result.of(ContentStatusCode.INTERNAL_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除文章", description = "删除指定ID的文章")
    @SecurityRequirement(name = "bearerAuth")
    public Result<Boolean> deleteContent(@PathVariable Long id) {
        try {
            // 检查文章是否存在
            Content existingContent = contentService.getById(id);
            if (existingContent == null) {
                return Result.of(ContentStatusCode.NOT_FOUND);
            }

            // 删除文章（标签关联会通过数据库级联删除或者在Service层处理）
            boolean result = contentService.removeById(id);
            return result ? Result.of(ContentStatusCode.SUCCESS, true)
                    : Result.of(ContentStatusCode.INTERNAL_ERROR, false);
        } catch (Exception e) {
            logger.error("删除文章时发生错误: {}", e.getMessage());
            return Result.of(ContentStatusCode.INTERNAL_ERROR);
        }
    }

    @GetMapping("/{id}/tags")
    @Operation(summary = "获取文章标签", description = "获取指定文章的标签列表")
    public Result<Map<String, Object>> getContentTags(@PathVariable Long id) {
        try {
            Content content = contentService.getById(id);
            if (content == null) {
                return Result.of(ContentStatusCode.NOT_FOUND);
            }

            List<Integer> tagIds = contentTagService.getTagIdsByContentId(id);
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
            logger.error("获取文章标签时发生错误: {}", e.getMessage());
            return Result.of(ContentStatusCode.INTERNAL_ERROR);
        }
    }

    @PostMapping("/{id}/tags")
    @Operation(summary = "更新文章标签", description = "更新指定文章的标签关联")
    @SecurityRequirement(name = "bearerAuth")
    public Result<Boolean> updateContentTags(@PathVariable Long id, @RequestBody Map<String, List<Integer>> request) {
        try {
            Content content = contentService.getById(id);
            if (content == null) {
                return Result.of(ContentStatusCode.NOT_FOUND);
            }

            List<Integer> tagIds = request.get("tagIds");
            if (tagIds == null) {
                return Result.of(ContentStatusCode.PARAM_ERROR);
            }

            // 验证所有标签ID是否存在
            for (Integer tagId : tagIds) {
                if (tagService.getById(tagId) == null) {
                    return Result.of(ContentStatusCode.PARAM_ERROR);
                }
            }

            boolean success = contentTagService.updateContentTags(id, tagIds);
            return success ? Result.of(ContentStatusCode.SUCCESS, true)
                    : Result.of(ContentStatusCode.INTERNAL_ERROR, false);
        } catch (Exception e) {
            logger.error("更新文章标签时发生错误: {}", e.getMessage());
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
