package com.jiyi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 迹忆后端入口。
 * 启动的时候如果没连 mysql，加 --spring.profiles.active=h2 走内存库。
 */
@SpringBootApplication
@MapperScan("com.jiyi.mapper")
public class JiyiApplication {

    public static void main(String[] args) {
        SpringApplication.run(JiyiApplication.class, args);
    }
}
