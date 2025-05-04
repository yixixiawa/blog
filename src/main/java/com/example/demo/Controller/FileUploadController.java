package com.example.demo.Controller;

import com.example.demo.response.Enum.ContentStatusCode;
import com.example.demo.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@CrossOrigin
@RestController
@RequestMapping("/upload")
@Tag(name = "文件上传", description = "文件上传相关接口")
public class FileUploadController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.base-url}")
    private String baseUrl;
    
    @Value("${file.allowed-extensions}")
    private String allowedExtensions;

    @PostMapping
    @Operation(summary = "上传图片", description = "上传图片并返回访问URL")
    public Result<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        try {
            // 验证文件类型
            String originalFilename = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFilename);
            
            if (!isValidImageExtension(fileExtension)) {
                return Result.of(ContentStatusCode.ERROR_NOT_PERMISSION, null);
            }

            // 创建存储目录
            String dateFolder = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            Path uploadPath = Paths.get(uploadDir, dateFolder);
            
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 生成唯一文件名
            String newFilename = UUID.randomUUID().toString() + "." + fileExtension;
            Path filePath = uploadPath.resolve(newFilename);
            
            // 保存文件
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // 动态生成文件URL
            String fileUrl = generateFileUrl(request, dateFolder, newFilename);
            
            // 返回结果
            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", newFilename);
            result.put("originalFilename", originalFilename);
            
            return Result.of(ContentStatusCode.SUCCESS, result);
            
        } catch (IOException e) {
            e.printStackTrace();
            return Result.of(ContentStatusCode.ERROR, null);
        }
    }
    
    /**
     * 动态生成文件URL的方法
     */
    private String generateFileUrl(HttpServletRequest request, String dateFolder, String filename) {
        // 方法1: 使用配置的baseUrl
        if (baseUrl != null && !baseUrl.isEmpty()) {
            return baseUrl + "/" + dateFolder + "/" + filename;
        }
        
        // 方法2: 动态构建URL (基于当前请求)
        return ServletUriComponentsBuilder.fromRequestUri(request)
                .replacePath(request.getContextPath() + "/files/" + dateFolder + "/" + filename)
                .build()
                .toUriString();
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return filename.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }
    
    /**
     * 验证文件扩展名是否合法
     */
    private boolean isValidImageExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return false;
        }
        String[] allowed = allowedExtensions.split(",");
        return Arrays.asList(allowed).contains(extension.toLowerCase());
    }
}
