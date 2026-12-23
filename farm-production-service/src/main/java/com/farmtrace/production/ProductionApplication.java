package com.farmtrace.production;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 生产服务启动类
 */
@SpringBootApplication(scanBasePackages = "com.farmtrace")
@EnableDiscoveryClient
@MapperScan("com.farmtrace.production.mapper")
public class ProductionApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductionApplication.class, args);
    }
}
