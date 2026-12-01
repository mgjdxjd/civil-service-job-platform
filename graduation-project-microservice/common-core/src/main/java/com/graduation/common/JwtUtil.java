// JWT工具类：负责Token的生成、解析和用户信息提取
package com.graduation.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;

public class JwtUtil {

    // 密钥：优先读环境变量 JWT_SECRET，其次读启动参数 -Djwt.secret，最后用本地开发默认值。
    // 生产环境请务必通过环境变量覆盖，且长度不要低于 32 位。
    private static final String SECRET = resolveSecret();
    // 过期时间 1 天
    private static final long EXPIRE = 86400 * 1000L;

    private static String resolveSecret() {
        String fromEnv = System.getenv("JWT_SECRET");
        if (fromEnv != null && !fromEnv.trim().isEmpty()) {
            return fromEnv.trim();
        }
        String fromProp = System.getProperty("jwt.secret");
        if (fromProp != null && !fromProp.trim().isEmpty()) {
            return fromProp.trim();
        }
        return "graduation2025-graduation2025-graduation2025";
    }

    /**
     * 生成 Token
     * @param userId   用户 ID
     * @param roleCode 角色编码（如 USER、REVIEWER、ADMIN）
     */
    public static String createToken(Long userId, String roleCode) {
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("role", roleCode)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE))
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    /**
     * 解析 Token
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从 Token 中获取用户 ID
     */
    public static Long getUserId(String token) {
        return Long.parseLong(parseToken(token).getSubject());
    }

    /**
     * 从 Token 中获取角色编码
     */
    public static String getRole(String token) {
        return parseToken(token).get("role", String.class);
    }
}
