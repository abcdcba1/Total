package com.example.board.core.auth.jwt;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.example.board.common.exceptions.AuthFailException;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtProvider {
    @Value("${jwt.secret-key}")
    private String securityKey;

    public String generateJwtToken(Instant now, Map<String, String> claims){
        long lifeTime = Long.parseLong(claims.getOrDefault("lifeTime", "0"));
        Map<String, Object> newClaims = new HashMap<>(claims);
        newClaims.keySet().removeAll(Set.of("lifeTime"));

        SecretKey key = Keys.hmacShaKeyFor(
            securityKey.getBytes(StandardCharsets.UTF_8)
        );
        Instant expirationTime = now.plus(lifeTime, ChronoUnit.SECONDS);
        return Jwts.builder()
            // header
            .header().type("JWT").and()
            .claims(newClaims)
            .issuer("board-project") // 발급자
            .subject("") // 제목
            .audience().add("board-server").and()
            .issuedAt(Date.from(now))
            .expiration(Date.from(expirationTime))
            .signWith(key, Jwts.SIG.HS256) 
            .compact();
    }

    private Claims getClaims(String token, boolean isStrict) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(
                securityKey.getBytes(StandardCharsets.UTF_8)
            );
            return Jwts.parser()
                .verifyWith(key)
                .requireIssuer("board-project")
                .requireAudience("board-server")
                .build()
                .parseSignedClaims(token)
                .getPayload();
        } catch (ExpiredJwtException e) {
            if (!isStrict) return e.getClaims();
            throw new AuthFailException("accessToken", "AUTH_NOT_MATCH", "토큰이 올바르지 않습니다.");
        } catch (Exception e) {
            throw new AuthFailException("accessToken", "AUTH_NOT_MATCH", "토큰이 올바르지 않습니다.");
        }
    }

    public Claims validateAccessToken(String token, boolean isStrict) {
        Claims claims = getClaims(token, isStrict);
        if (claims.get("accountId", String.class) == null) {
            throw new AuthFailException("accessToken", "AUTH_NOT_MATCH", "토큰이 올바르지 않습니다.");
        }
        if (claims.get("role", String.class) == null) {
            throw new AuthFailException("accessToken", "AUTH_NOT_MATCH", "토큰이 올바르지 않습니다.");
        }
        if (claims.get("sessionId", String.class) == null) {
            throw new AuthFailException("accessToken", "AUTH_NOT_MATCH", "토큰이 올바르지 않습니다.");
        }
        return claims;
    }

    public String validateRefreshToken(String token) {
        Claims claims = getClaims(token, true);
        
        // Refresh Token은 sessionId만 있으면 됨
        String sessionId = claims.get("sessionId", String.class);
        if (sessionId == null) {
            throw new JwtException("Refresh Token에 sessionId가 없습니다.");
        }
        return sessionId;
    }
}
