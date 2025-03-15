package com.example.demo;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 博客系统主应用程序入口
 * <p>
 * 基于Spring Boot 3.4.3和MyBatis-Plus 3.5.5构建的博客系统
 * 提供用户管理、内容管理等功能
 * </p>
 *
 * @author 管理员
 * @version 1.0.0
 * @since 2025-03-13
 */
@SpringBootApplication
@MapperScan({ "com.example.demo.Mapper" })
@EnableAsync
@EnableScheduling
public class DemoApplication {

	private static final Logger logger = LoggerFactory.getLogger(DemoApplication.class);

	public static void main(String[] args) {
		logger.info("系统启动中...");
		SpringApplication app = new SpringApplication(DemoApplication.class);
		// 可以在这里添加自定义启动配置
		// app.setDefaultProperties(...);
		app.run(args);
		logger.info("系统启动完成！");
	}
}