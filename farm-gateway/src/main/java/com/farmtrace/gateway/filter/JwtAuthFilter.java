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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 网关统一鉴权过滤器。
 * <p>白名单（登录、注册、溯源查询、静态页面）直接放行，其余接口必须携带合法的
 * Authorization: Bearer &lt;token&gt;；写操作还要校验角色（ADMIN / ENTERPRISE / FARMER）。</p>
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

    /**
     * 写操作（POST/PUT/DELETE）允许的角色：路径前缀 -> 角色集合。
     * ADMIN 始终允许，不需要列出；未列出的写路径（如 /api/dict、/api/auth/users）
     * 默认只有 ADMIN 可写。
     */
    private static final Map<String, Set<String>> WRITE_RULES = new LinkedHashMap<>();

    static {
        // 农事记录与投入品使用：农户录入，企业管理员可代录
        for (String p : List.of("/api/farming", "/api/usage")) {
            WRITE_RULES.put(p, Set.of("FARMER", "ENTERPRISE"));
        }
        // 生产与流通业务、主数据、溯源生成与事件：企业管理员
        for (String p : List.of("/api/batch", "/api/inspection", "/api/process", "/api/package",
                "/api/warehouse", "/api/stock", "/api/logistics", "/api/dealer", "/api/sale",
                "/api/recall", "/api/farmer", "/api/enterprise", "/api/base", "/api/plot",
                "/api/category", "/api/product", "/api/material",
                "/api/trace/generate", "/api/trace/event")) {
            WRITE_RULES.put(p, Set.of("ENTERPRISE"));
        }
    }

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

        String role = claims.get("role", String.class);
        if (role == null) {
            role = "";
        }

        // 角色校验：用户与角色管理仅管理员可用
        if (ADMIN_ONLY.stream().anyMatch(path::startsWith) && !"ADMIN".equals(role)) {
            return forbidden(exchange, "无权限：仅管理员可操作");
        }

        // 角色校验：写操作限定在各自业务范围内（ADMIN 不受限）
        if (isWrite(method) && !"ADMIN".equals(role) && !canWrite(path, role)) {
            return forbidden(exchange, "无权限：当前角色不能执行该操作");
        }
        return chain.filter(exchange);
    }

    private boolean isWrite(String method) {
        return "POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method);
    }

    private boolean canWrite(String path, String role) {
        for (Map.Entry<String, Set<String>> entry : WRITE_RULES.entrySet()) {
            String prefix = entry.getKey();
            if (path.equals(prefix) || path.startsWith(prefix + "/")) {
                return entry.getValue().contains(role);
            }
        }
        return false;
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
