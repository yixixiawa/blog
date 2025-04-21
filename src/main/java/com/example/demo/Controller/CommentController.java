package com.example.demo.Controller;

import com.example.demo.Service.CommentService;
import com.example.demo.response.Enum.ContentStatusCode;
import com.example.demo.response.Result;
import com.example.demo.Bean.Comment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/comment")
@Tag(name = "评论管理", description = "评论相关接口")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/add")
    @Operation(summary = "添加评论", description = "添加新评论或回复")
    public Result<Boolean> addComment(@RequestBody Comment comment) {
        if (comment.getContentId() == null || comment.getUserId() == null || 
            comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            return Result.of(ContentStatusCode.ERROR_NOT_NULL);
        }
        
        boolean success = commentService.addComment(comment);
        return success 
            ? Result.of(ContentStatusCode.SUCCESS, true)
            : Result.of(ContentStatusCode.ERROR, false);
    }
    
    @GetMapping("/list/{contentId}")
    @Operation(summary = "获取文章评论", description = "获取指定文章的评论列表")
    public Result<List<Map<String, Object>>> getComments(
            @Parameter(description = "文章ID", required = true) @PathVariable Long contentId) {
        
        List<Map<String, Object>> comments = commentService.getCommentTreeByContentId(contentId);
        return Result.of(ContentStatusCode.SUCCESS, comments);
    }
    
    @GetMapping("/count/{contentId}")
    @Operation(summary = "获取评论数", description = "获取指定文章的评论数")
    public Result<Integer> getCommentCount(
            @Parameter(description = "文章ID", required = true) @PathVariable Long contentId) {
        
        int count = commentService.getCommentCount(contentId);
        return Result.of(ContentStatusCode.SUCCESS, count);
    }
    
    @PutMapping("/approve/{commentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "审核评论", description = "审核通过指定评论")
    public Result<Boolean> approveComment(
            @Parameter(description = "评论ID", required = true) @PathVariable Long commentId) {
        
        boolean success = commentService.updateCommentStatus(commentId, "approved");
        return success 
            ? Result.of(ContentStatusCode.SUCCESS, true)
            : Result.of(ContentStatusCode.ERROR, false);
    }
    
    @PutMapping("/reject/{commentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "拒绝评论", description = "拒绝指定评论")
    public Result<Boolean> rejectComment(
            @Parameter(description = "评论ID", required = true) @PathVariable Long commentId) {
        
        boolean success = commentService.updateCommentStatus(commentId, "rejected");
        return success 
            ? Result.of(ContentStatusCode.SUCCESS, true)
            : Result.of(ContentStatusCode.ERROR, false);
    }
    
    @DeleteMapping("/delete/{commentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除评论", description = "删除指定评论及其回复")
    public Result<Boolean> deleteComment(
            @Parameter(description = "评论ID", required = true) @PathVariable Long commentId) {
        
        boolean success = commentService.deleteComment(commentId);
        return success 
            ? Result.of(ContentStatusCode.SUCCESS, true)
            : Result.of(ContentStatusCode.ERROR, false);
    }
}
