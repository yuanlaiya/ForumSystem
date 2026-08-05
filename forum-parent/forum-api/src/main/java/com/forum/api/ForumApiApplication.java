package com.forum.api;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 论坛系统启动类
 */
@SpringBootApplication
@MapperScan("com.forum.dao.mapper")
@ComponentScan(basePackages = "com.forum")
@EnableScheduling // 启用定时任务
public class ForumApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ForumApiApplication.class, args);
        System.out.println("========================================");
        System.out.println("论坛系统启动成功！");
        System.out.println("API 文档地址：http://localhost:8080/doc.html");
        System.out.println("========================================");
    }
}
