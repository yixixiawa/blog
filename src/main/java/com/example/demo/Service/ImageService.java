package com.example.demo.Service;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;

@Service
public class ImageService {
    private static final Logger logger = LoggerFactory.getLogger(ImageService.class);
    
    @Value("${file.base-url}")
    private String baseUrl;
    
    @Value("${server.servlet.context-path}")
    private String contextPath;
    
    /**
     * 获取图片URL，提供多种URL格式的支持
     * 
     * @param imagePath 相对路径，如 "2023/05/21/image.jpg"
     * @param request HTTP请求对象，用于动态构建URL
     * @return 包含多种URL格式的Map
     */
    public Map<String, String> getImageUrls(String imagePath, HttpServletRequest request) {
        Map<String, String> urls = new HashMap<>();
        
        // 1. 配置的基础URL
        urls.put("configUrl", baseUrl + "/" + imagePath);
        
        // 2. 基于当前请求的动态URL
        String host = request.getServerName();
        int port = request.getServerPort();
        String scheme = request.getScheme();
        
        String dynamicUrl = UriComponentsBuilder.newInstance()
                .scheme(scheme)
                .host(host)
                .port(port == 80 || port == 443 ? -1 : port)
                .path(contextPath + "/files/" + imagePath)
                .build()
                .toUriString();
        
        urls.put("dynamicUrl", dynamicUrl);
        
        // 3. 相对路径
        urls.put("relativePath", contextPath + "/files/" + imagePath);
        
        logger.info("Generated image URLs: {}", urls);
        return urls;
    }
    
    /**
     * 获取最佳可用的图片URL
     */
    public String getBestImageUrl(String imagePath, HttpServletRequest request) {
        // 如果有配置的基础URL，优先使用
        if (baseUrl != null && !baseUrl.isEmpty()) {
            return baseUrl + "/" + imagePath;
        }
        
        // 否则构建动态URL
        String host = request.getServerName();
        int port = request.getServerPort();
        String scheme = request.getScheme();
        
        return UriComponentsBuilder.newInstance()
                .scheme(scheme)
                .host(host)
                .port(port == 80 || port == 443 ? -1 : port)
                .path(contextPath + "/files/" + imagePath)
                .build()
                .toUriString();
    }
}
