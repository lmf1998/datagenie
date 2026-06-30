package com.datagenie.gateway.filter;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

/**
 * 认证过滤器
 * 白名单路径跳过认证，其他路径验证Token并透传用户信息
 */
@Slf4j
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    /** 白名单（跳过认证） */
    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
            "/auth/login",
            "/auth/logout",
            "/health",
            "/doc.html",
            "/swagger-ui",
            "/webjars",
            "/v2/api-docs",
            "/h2-console"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 白名单放行
        for (String excludePath : EXCLUDE_PATHS) {
            if (path.contains(excludePath)) {
                return chain.filter(exchange);
            }
        }

        // 提取Token：Header satoken → Cookie satoken
        String token = exchange.getRequest().getHeaders().getFirst("satoken");
        if (StrUtil.isBlank(token)) {
            token = extractCookieToken(exchange);
        }

        if (StrUtil.isBlank(token)) {
            log.warn("认证失败：未提供Token, path={}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // 验证Token（简化版，直接透传）
        // 生产环境应使用Sa-Token进行验证
        try {
            Object loginId = StpUtil.getLoginIdByToken(token);
            if (loginId == null) {
                log.warn("认证失败：Token无效, path={}", path);
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            // 透传用户信息到下游服务
            ServerHttpRequest request = exchange.getRequest().mutate()
                    .header("X-User-Id", String.valueOf(loginId))
                    .header("X-Username", String.valueOf(loginId))
                    .header("X-Account", String.valueOf(loginId))
                    .build();

            return chain.filter(exchange.mutate().request(request).build());
        } catch (Exception e) {
            log.warn("认证异常：{}, path={}", e.getMessage(), path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    /**
     * 从Cookie中提取satoken
     */
    private String extractCookieToken(ServerWebExchange exchange) {
        HttpCookie cookie = exchange.getRequest().getCookies().getFirst("satoken");
        return cookie != null ? cookie.getValue() : null;
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
