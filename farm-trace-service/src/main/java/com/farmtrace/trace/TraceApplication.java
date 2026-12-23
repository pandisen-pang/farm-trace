package com.farmtrace.trace;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 溯源服务启动类
 */
@SpringBootApplication(scanBasePackages = "com.farmtrace")
@EnableDiscoveryClient
@EnableFeignClients
@EnableCaching
@MapperScan("com.farmtrace.trace.mapper")
public class TraceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TraceApplication.class, args);
    }
}
