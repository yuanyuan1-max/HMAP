package com.hmap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 哈信息创客map项目管理系统启动类
 */
@SpringBootApplication
@EnableScheduling
public class HMapApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(HMapApplication.class, args);
        System.out.println("哈信息创客map项目管理系统启动成功！");
        System.out.println("访问地址: http://localhost:8080/api");
    }
}
