// JWT工具类：负责Token的生成、解析和用户信息提取
package com.graduation.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;

public class JwtUtil {

    // 密钥：优先读环境变量 JWT_SECRET，其次读启动参数 -Djwt.secret；
    // 都没有时随机生成一个（重启后旧 Token 失效），避免源码中出现固定密钥。
    private static final String SECRET = resolveSecret();
    // 过期时间 1 天
    private static final long EXPIRE = 86400 * 1000L;

    /** 至少 32 位才认为可用 */
    private static String resolveSecret() {
        String fromEnv = System.getenv("JWT_SECRET");
        if (fromEnv != null && fromEnv.trim().length() >= 32) {
            return fromEnv.trim();
        }
        String fromProp = System.getProperty("jwt.secret");
        if (fromProp != null && fromProp.trim().length() >= 32) {
            return fromProp.trim();
        }
        System.err.println("[JWT] 未配置 JWT_SECRET（至少 32 位），已生成临时密钥；"
                + "重启后旧 Token 会失效，生产环境请通过环境变量注入。");
        return randomSecret();
    }

    private static String randomSecret() {
        byte[] bytes = new byte[32];
        new java.security.SecureRandom().nextBytes(bytes);
        StringBuilder sb = new StringBuilder(64);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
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
