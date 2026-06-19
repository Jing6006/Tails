package org.lj.tails.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

public class JwtUtils {

    // 密钥
    private static final String SIGNING_KEY = "bGlqaW5n";
    
    // 12小时的过期时间（毫秒）
    private static final long EXPIRATION_TIME = 12 * 60 * 60 * 1000L; // 12小时

    /**
     * 生成JWT令牌
     * @param claims 令牌中携带的数据
     * @return 生成的JWT令牌
     */
    public static String generateToken(Map<String, Object> claims) {
        Date expirationDate = new Date(System.currentTimeMillis() + EXPIRATION_TIME);
        
        return Jwts.builder()
                .addClaims(claims)
                .setExpiration(expirationDate)
                .signWith(SignatureAlgorithm.HS256, SIGNING_KEY)
                .compact();
    }

    /**
     * 解析JWT令牌
     * @param token JWT令牌
     * @return 令牌中包含的声明信息
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(SIGNING_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
}