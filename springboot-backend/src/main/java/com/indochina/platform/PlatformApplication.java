package com.indochina.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 中印尼国际产教融合信息平台应用程序入口
 */
@SpringBootApplication
@MapperScan("com.indochina.platform.repository")
public class PlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlatformApplication.class, args);
    }
}