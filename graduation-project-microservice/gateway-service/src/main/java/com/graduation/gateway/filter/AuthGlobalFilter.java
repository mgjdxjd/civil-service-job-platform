// 全局认证过滤器：实现JWT Token验证、白名单放行和角色权限控制
package com.graduation.gateway.filter;

import com.graduation.common.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    // 白名单路径（同时支持带/api前缀和不带前缀的请求）
    private static final List<String> WHITE_LIST = List.of(
            "/api/user/login",
            "/api/user/register",
            "/user/login",
            "/user/register",
            "/actuator/health",
            "/uploads/**"  // ✅ 静态资源访问白名单
    );

    // 角色限制路径（同时支持带/api前缀和不带前缀的请求）
    private static final Map<String, List<String>> ROLE_REQUIRED = new LinkedHashMap<>();
    static {
        ROLE_REQUIRED.put("/api/admin", List.of("ADMIN"));
        ROLE_REQUIRED.put("/admin", List.of("ADMIN"));
        ROLE_REQUIRED.put("/api/exam/manage", List.of("ADMIN", "REVIEWER"));
        ROLE_REQUIRED.put("/exam/manage", List.of("ADMIN", "REVIEWER"));
        ROLE_REQUIRED.put("/api/ai/config", List.of("ADMIN"));
        ROLE_REQUIRED.put("/ai/config", List.of("ADMIN"));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        String path = request.getURI().getPath();

        // 直接放行 OPTIONS 预检请求，让 CORS 过滤器处理
        if (request.getMethod() == HttpMethod.OPTIONS) {
            response.setStatusCode(HttpStatus.OK);
            return response.setComplete();
        }

        // 1. 白名单放行
        if (WHITE_LIST.stream().anyMatch(path::equals)) {
            return chain.filter(exchange);
        }

        // 2. Token 检查
        String token = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (token == null || !token.startsWith("Bearer ")) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return response.setComplete();
        }

        // 3. Token 解析
        Claims claims;
        try {
            token = token.substring(7);
            claims = JwtUtil.parseToken(token);
        } catch (Exception e) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return response.setComplete();
        }

        String role = claims.get("role", String.class);
        String userId = claims.getSubject();

        // 4. 角色权限检查
        for (Map.Entry<String, List<String>> entry : ROLE_REQUIRED.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                if (role == null || !entry.getValue().contains(role)) {
                    response.setStatusCode(HttpStatus.FORBIDDEN);
                    return response.setComplete();
                }
                break;
            }
        }

        // 5. 鉴权通过
        request.mutate()
                .header("userId", userId)
                .header("role", role)
                .build();
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // 确保在 CORS 过滤器之后执行（CORS 过滤器默认 order 是 0）
        return 1;
    }
}