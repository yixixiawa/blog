package com.example.demo.Controller;

import com.example.demo.Bean.TagName;
import com.example.demo.Bean.Content;
import com.example.demo.Service.TagService;
import com.example.demo.Service.ContentTagService;
import com.example.demo.Service.ContentService;
import com.example.demo.response.Enum.TagStatusCode;
import com.example.demo.response.Enum.GeneralStatusCode;
import com.example.demo.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/tag")
@Tag(name = "标签管理", description = "标签相关接口")
public class TagController {
    private static final Logger logger = LoggerFactory.getLogger(TagController.class);

    @Autowired
    private TagService tagService;

    @Autowired
    private ContentTagService contentTagService;

    @Autowired
    private ContentService contentService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping
    @Operation(summary = "获取所有标签", description = "获取所有可用标签")
    public Result<List<TagName>> getAllTags() {
        try {
            List<TagName> tags = tagService.list();
            if (tags == null || tags.isEmpty()) {
                return Result.of(TagStatusCode.GET_TAG_NAME_FAIL);
            }
            return Result.of(TagStatusCode.GET_TAG_NAME_SUCCESS, tags);
        } catch (AccessDeniedException e) {
            logger.error("访问被拒绝: {}", e.getMessage());
            return Result.of(GeneralStatusCode.UNAUTHORIZED);
        } catch (Exception e) {
            logger.error("获取标签时发生错误: {}", e.getMessage());
            return Result.of(GeneralStatusCode.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取标签", description = "获取指定ID的标签")
    public Result<TagName> getTag(@PathVariable Integer id) {
        TagName tag = tagService.getById(id);
        if (tag == null) {
            return Result.of(TagStatusCode.COULD_NOT_FIND_TAG);
        }
        return Result.of(TagStatusCode.GET_TAG_NAME_SUCCESS, tag);
    }

    @PostMapping
    @Operation(summary = "创建标签", description = "创建新标签")
    @SecurityRequirement(name = "bearerAuth")
    public Result<TagName> createTag(@RequestBody TagName tag) {
        try {
            // 输入验证
            if (tag.getTagName() == null || tag.getTagName().trim().isEmpty()) {
                return Result.of(TagStatusCode.ADD_TAGS_FAIL);
            }

            if (tag.getTagName().length() > 50) {
                return Result.of(TagStatusCode.ADD_TAGS_FAIL);
            }

            // 检查标签名是否已存在
            if (tagService.getByName(tag.getTagName()) != null) {
                return Result.of(TagStatusCode.TAG_ALREADY_EXISTS);
            }

            // 设置创建时间和更新时间
            LocalDateTime now = LocalDateTime.now();
            tag.setCreateTime(now.format(DATE_FORMATTER));
            tag.setUpdateTime(now.format(DATE_FORMATTER));

            // 如果未设置，默认为激活状态
            if (tag.getIsActive() == null) {
                tag.setIsActive(true);
            }

            boolean success = tagService.save(tag);
            return success ? Result.of(TagStatusCode.ADD_TAGS_SUCCESS, tag) : Result.of(TagStatusCode.ADD_TAGS_FAIL);
        } catch (Exception e) {
            logger.error("创建标签时发生错误: {}", e.getMessage());
            return Result.of(GeneralStatusCode.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新标签", description = "更新标签信息")
    @SecurityRequirement(name = "bearerAuth")
    public Result<TagName> updateTag(@PathVariable Integer id, @RequestBody TagName tag) {
        try {
            // 输入验证
            if (tag.getTagName() == null || tag.getTagName().trim().isEmpty()) {
                return Result.of(TagStatusCode.UPDATE_TAGS_FAIL);
            }

            if (tag.getTagName().length() > 50) {
                return Result.of(TagStatusCode.UPDATE_TAGS_FAIL);
            }

            TagName existingTag = tagService.getById(id);
            if (existingTag == null) {
                return Result.of(TagStatusCode.COULD_NOT_FIND_TAG);
            }

            // 检查新标签名是否已存在（且不是当前标签）
            TagName duplicateTag = tagService.getByName(tag.getTagName());
            if (duplicateTag != null && !duplicateTag.getTagId().equals(id)) {
                return Result.of(TagStatusCode.TAG_ALREADY_EXISTS);
            }

            // 更新标签信息
            tag.setTagId(id);
            tag.setUpdateTime(LocalDateTime.now().format(DATE_FORMATTER));
            // 保留原有的创建时间
            tag.setCreateTime(existingTag.getCreateTime());

            boolean success = tagService.updateById(tag);
            return success ? Result.of(TagStatusCode.UPDATE_TAGS_SUCCESS, tag)
                    : Result.of(TagStatusCode.UPDATE_TAGS_FAIL);
        } catch (Exception e) {
            logger.error("更新标签时发生错误: {}", e.getMessage());
            return Result.of(GeneralStatusCode.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除标签", description = "删除指定ID的标签")
    @SecurityRequirement(name = "bearerAuth")
    public Result<Boolean> deleteTag(@PathVariable Integer id) {
        try {
            // 检查标签是否存在
            TagName existingTag = tagService.getById(id);
            if (existingTag == null) {
                return Result.of(TagStatusCode.COULD_NOT_FIND_TAG);
            }

            // 检查是否有文章正在使用此标签
            List<Long> contentIds = contentTagService.getContentIdsByTagId(id);
            if (!contentIds.isEmpty()) {
                return Result.of(TagStatusCode.REMOVE_TAGS_FAIL);
            }

            boolean success = tagService.removeById(id);
            return success ? Result.of(TagStatusCode.REMOVE_TAGS_SUCCESS, true)
                    : Result.of(TagStatusCode.REMOVE_TAGS_FAIL, false);
        } catch (Exception e) {
            logger.error("删除标签时发生错误: {}", e.getMessage());
            return Result.of(GeneralStatusCode.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/article/{contentId}")
    @Operation(summary = "获取文章标签", description = "获取指定文章的标签列表")
    public Result<List<TagName>> getArticleTags(@PathVariable Long contentId) {
        try {
            List<Integer> tagIds = contentTagService.getTagIdsByContentId(contentId);
            if (tagIds.isEmpty()) {
                return Result.of(TagStatusCode.GET_TAG_NAME_SUCCESS, List.of());
            }

            List<TagName> tags = tagService.listByIds(tagIds);
            return Result.of(TagStatusCode.GET_TAG_NAME_SUCCESS, tags);
        } catch (Exception e) {
            logger.error("获取文章标签时发生错误: {}", e.getMessage());
            return Result.of(GeneralStatusCode.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{tagId}/contents")
    @Operation(summary = "获取标签下的所有内容", description = "根据标签ID获取关联的所有文章内容")
    public Result<List<Content>> getContentsByTagId(@PathVariable Integer tagId) {
        try {
            // 先验证标签是否存在
            TagName tag = tagService.getById(tagId);
            if (tag == null) {
                return Result.of(TagStatusCode.COULD_NOT_FIND_TAG);
            }

            List<Long> contentIds = contentTagService.getContentIdsByTagId(tagId);
            if (contentIds.isEmpty()) {
                return Result.of(TagStatusCode.GET_TAG_NAME_SUCCESS, List.of());
            }

            List<Content> contents = contentService.listByIds(contentIds);
            return Result.of(TagStatusCode.GET_TAG_NAME_SUCCESS, contents);

        } catch (Exception e) {
            logger.error("获取标签内容时发生错误: {}", e.getMessage());
            return Result.of(GeneralStatusCode.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/article/{contentId}")
    @Operation(summary = "更新文章标签", description = "更新指定文章的标签关联")
    @SecurityRequirement(name = "bearerAuth")
    public Result<Boolean> updateArticleTags(
            @PathVariable Long contentId,
            @RequestBody Map<String, List<Integer>> request) {
        try {
            List<Integer> tagIds = request.get("tagIds");
            if (tagIds == null) {
                return Result.of(TagStatusCode.UPDATE_TAGS_FAIL);
            }

            // 验证所有标签ID是否存在
            for (Integer tagId : tagIds) {
                if (tagService.getById(tagId) == null) {
                    return Result.of(TagStatusCode.COULD_NOT_FIND_TAG);
                }
            }

            boolean success = contentTagService.updateContentTags(contentId, tagIds);
            return success ? Result.of(TagStatusCode.UPDATE_TAGS_SUCCESS, true)
                    : Result.of(TagStatusCode.UPDATE_TAGS_FAIL, false);
        } catch (Exception e) {
            logger.error("更新文章标签时发生错误: {}", e.getMessage());
            return Result.of(GeneralStatusCode.INTERNAL_SERVER_ERROR);
        }
    }
}
