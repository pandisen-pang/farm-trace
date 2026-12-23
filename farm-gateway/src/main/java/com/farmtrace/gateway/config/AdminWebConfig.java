package com.farmtrace.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import java.net.URI;

/**
 * 管理端静态页入口处理。
 * <p>Spring Boot 的欢迎页只对根路径 "/" 生效，放在 static/admin/ 下的 Vue 构建产物
 * 无法通过 http://host:8080/admin/ 直接访问，这里做一次重定向到 index.html。</p>
 */
@Configuration
public class AdminWebConfig {

    @Bean
    public RouterFunction<ServerResponse> adminIndexRoute() {
        return RouterFunctions.route(RequestPredicates.GET("/admin").or(RequestPredicates.GET("/admin/")),
                request -> ServerResponse.temporaryRedirect(URI.create("/admin/index.html"))
                        .contentType(MediaType.TEXT_HTML)
                        .build());
    }
}
