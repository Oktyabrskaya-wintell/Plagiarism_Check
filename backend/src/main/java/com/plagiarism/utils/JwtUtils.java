package com.plagiarism.utils;

import com.plagiarism.entity.UserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    private SecretKey getSigningKey() {
        // HS512 需要至少 512-bit (64 bytes) 的密钥
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成JWT token
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userDetails.getId());
        claims.put("username", userDetails.getUsername());
        claims.put("role", userDetails.getRole());
        claims.put("realName", userDetails.getRealName());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration * 1000))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 从token中获取用户信息
     */
    public UserDetails getUserFromToken(String token) {
        try {
            Claims claims = parseClaims(token);

            UserDetails userDetails = new UserDetails();
            userDetails.setId(Long.parseLong(claims.get("userId").toString()));
            userDetails.setUsername(claims.get("username").toString());
            userDetails.setRole(Integer.parseInt(claims.get("role").toString()));
            userDetails.setRealName(claims.get("realName").toString());

            return userDetails;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从token中解析Claims
     */
    public Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 验证token是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * token是否过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseClaims(token);
            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 刷新token
     */
    public String refreshToken(String token) {
        if (isTokenExpired(token)) {
            return null;
        }
        UserDetails userDetails = getUserFromToken(token);
        return generateToken(userDetails);
    }
}
