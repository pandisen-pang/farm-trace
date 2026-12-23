package com.farmtrace.circulation;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 流通服务启动类
 */
@SpringBootApplication(scanBasePackages = "com.farmtrace")
@EnableDiscoveryClient
@MapperScan("com.farmtrace.circulation.mapper")
public class CirculationApplication {

    public static void main(String[] args) {
        SpringApplication.run(CirculationApplication.class, args);
    }
}
