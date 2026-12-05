package com.itheima.common.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT 工具类：负责令牌的生成与解析
 */
public class JwtUtil {

    // 签名密钥：HMAC-SHA 要求密钥 >= 32 字节，且生成与解析必须使用同一个密钥
    private static final SecretKey KEY =
            Keys.hmacShaKeyFor("chentao-tlias-web-ai-project02-jwt-secret".getBytes(StandardCharsets.UTF_8));

    // 令牌有效期：1 小时（单位毫秒）
    private static final long EXPIRATION = 12 * 3600 * 1000L;

    // 工具类禁止实例化
    private JwtUtil() {
    }

    /**
     * 生成 JWT 令牌
     *
     * @param claims 自定义载荷数据（如 id、username）
     * @return 签名后的 token 字符串
     */
    public static String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(KEY)
                .compact();
    }

    /**
     * 生成"永久令牌"：不设置过期时间（无 exp 声明），仅供本地测试与接口调试使用，正式业务请勿使用
     *
     * @param claims 自定义载荷数据（如 id、username）
     * @return 不会过期的 token 字符串
     */
    public static String generatePermanentToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .signWith(KEY)
                .compact();
    }

    /**
     * 解析 JWT 令牌（同时校验签名与有效期）
     *
     * @param token 令牌字符串
     * @return 载荷数据
     * @throws io.jsonwebtoken.JwtException 签名不合法、已过期或格式错误时抛出
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
