package com.jiyi.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * token 的签发和解析。
 * 注意 jjwt 0.9.1 的 iat/exp 是秒级精度，同一秒签出来的 token 是一模一样的，
 * 写单测的时候如果要比对 token 差异，记得手动错开时间。
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-minutes:720}")
    private long expireMinutes;

    private Key signKey() {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), SignatureAlgorithm.HS256.getJcaName());
    }

    /**
     * 签发 token，uid 放自定义 claim 里，subject 用用户名方便排查问题。
     */
    public String generate(Long userId, String username) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + expireMinutes * 60L * 1000L);
        return Jwts.builder()
                .setSubject(username)
                .claim("uid", userId)
                .setIssuedAt(now)
                .setExpiration(expire)
                .signWith(SignatureAlgorithm.HS256, signKey())
                .compact();
    }

    /**
     * 解析失败（过期、签名不对、格式错）统一返回 null，上层当未登录处理。
     */
    public Claims parse(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(signKey())
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }

    public Long getUserId(Claims claims) {
        Object uid = claims.get("uid");
        if (uid == null) {
            return null;
        }
        // 数字型的 claim 被反序列化成 Integer 了，这里转一下更保险
        return Long.valueOf(uid.toString());
    }

    public long getExpireMinutes() {
        return expireMinutes;
    }
}
