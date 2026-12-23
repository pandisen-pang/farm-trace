package com.farmtrace.production.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * 静态资源映射：把上传目录暴露为 /files/**。
 * <p>上传的文件保存在 farm.upload-dir（默认 ./uploads），
 * 通过 http://localhost:8080/files/2026/12/xxx.pdf 即可访问（网关已放行 /files/**）。</p>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${farm.upload-dir:./uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(uploadDir).toAbsolutePath().normalize().toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/files/**").addResourceLocations(location);
    }
}
