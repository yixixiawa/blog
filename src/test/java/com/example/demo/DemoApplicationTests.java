package com.example.demo;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DemoApplicationTests {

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
