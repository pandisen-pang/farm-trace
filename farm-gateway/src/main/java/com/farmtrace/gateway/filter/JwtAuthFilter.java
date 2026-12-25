package com.farmtrace.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 网关统一鉴权过滤器。
 * <p>白名单（登录、扫码溯源、静态页面）直接放行，其余接口必须携带合法的
 * Authorization: Bearer &lt;token&gt;。</p>
 * <p>说明：网关是 WebFlux 技术栈，为避免引入 spring-web/mybatis 依赖，
 * 这里只保留一个轻量的 JWT 校验工具，密钥与 farm-common 中的 JwtUtil 保持一致。</p>
 */
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private static final String SECRET = "farm-trace-jwt-secret-key-2026-please-change-me";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    /** 无需登录即可访问的路径前缀 */
    private static final List<String> WHITE_LIST = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/files/",
            "/index.html",
            "/favicon.ico",
            "/actuator"
    );

    /** /api/trace/ 下需要登录的保留路径（不能被当作溯源码放行） */
    private static final java.util.Set<String> TRACE_RESERVED = java.util.Set.of("list", "stats");

    /** 只有 ADMIN 角色可以访问的路径前缀 */
    private static final List<String> ADMIN_ONLY = List.of(
            "/api/auth/users",
            "/api/auth/roles"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod() == null ? "" : exchange.getRequest().getMethod().name();
        if ("/".equals(path) || WHITE_LIST.stream().anyMatch(path::startsWith) || isPublicTraceQuery(path, method)) {
            return chain.filter(exchange);
        }

        String auth = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return unauthorized(exchange, "未登录，请先获取 Token");
        }
        Claims claims;
        try {
            claims = Jwts.parser().verifyWith(KEY).build().parseSignedClaims(auth.substring(7)).getPayload();
        } catch (Exception e) {
            log.warn("Token 校验失败：{}", e.getMessage());
            return unauthorized(exchange, "Token 无效或已过期");
        }

        // 角色校验：用户与角色管理仅管理员可用
        if (ADMIN_ONLY.stream().anyMatch(path::startsWith)) {
            String role = claims.get("role", String.class);
            if (!"ADMIN".equals(role)) {
                return forbidden(exchange, "无权限：仅管理员可操作");
            }
        }
        return chain.filter(exchange);
    }

    /**
     * 公开的溯源查询：GET /api/trace/{code} 与 GET /api/trace/events/{code}。
     * <p>注意：/api/trace/generate、/api/trace/event、/api/trace/list、/api/trace/stats 必须登录，
     * 不能再用 startsWith("/api/trace") 整体放行，否则任何人都能伪造溯源码、篡改事件。</p>
     */
    private boolean isPublicTraceQuery(String path, String method) {
        if (!"GET".equalsIgnoreCase(method)) {
            return false;
        }
        if (path.startsWith("/api/trace/events/")) {
            return true;
        }
        if (path.matches("^/api/trace/[^/]+$")) {
            return !TRACE_RESERVED.contains(path.substring("/api/trace/".length()));
        }
        return false;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) {
        return writeJson(exchange, HttpStatus.UNAUTHORIZED, 401, msg);
    }

    private Mono<Void> forbidden(ServerWebExchange exchange, String msg) {
        return writeJson(exchange, HttpStatus.FORBIDDEN, 403, msg);
    }

    private Mono<Void> writeJson(ServerWebExchange exchange, HttpStatus status, int code, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = ("{\"code\":" + code + ",\"msg\":\"" + msg + "\",\"data\":null}").getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(body);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
