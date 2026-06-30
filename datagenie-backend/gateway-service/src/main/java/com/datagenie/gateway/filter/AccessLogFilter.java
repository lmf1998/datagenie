package com.datagenie.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 访问日志过滤器
 * 记录请求的traceId、IP、方法、路径、状态码、耗时
 */
@Slf4j(topic = "access")
@Component
public class AccessLogFilter implements GlobalFilter, Ordered {

    private static final String START_TIME_ATTR = "startTime";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        exchange.getAttributes().put(START_TIME_ATTR, System.currentTimeMillis());

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            Long startTime = exchange.getAttribute(START_TIME_ATTR);
            if (startTime != null) {
                long cost = System.currentTimeMillis() - startTime;
                String traceId = exchange.getAttributeOrDefault("traceId", "-");
                String ip = exchange.getRequest().getRemoteAddress() != null
                        ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                        : "-";
                String method = exchange.getRequest().getMethodValue();
                String path = exchange.getRequest().getURI().getPath();
                Integer status = exchange.getResponse().getStatusCode() != null
                        ? exchange.getResponse().getStatusCode().value()
                        : -1;

                log.info("traceId={} | ip={} | method={} | path={} | status={} | cost={}ms",
                        traceId, ip, method, path, status, cost);
            }
        }));
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
