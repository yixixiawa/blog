package com.example.demo.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
//    跨域还存在部分问题，这个跨域放行了所有可以修改的部分，用户只能使用post部分，无法对其他部分进行修改
    @Override
    public void addCorsMappings(CorsRegistry registry) {
//
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:23357")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}