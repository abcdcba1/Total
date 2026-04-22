package com.example.board.core.auth.jwt.dto;
import java.util.Map;
public class TokenDTO {
    public record AccessTokenInfo(
        String accountId,
        String role,
        String sessionId
    ) {
        public Map<String, String> toClaims() {
            return Map.of(
                "accountId", accountId,
                "role", role,
                "sessionId", sessionId,
                "lifeTime", Long.toString(15*60L)
            );
        }
    }

    public record RefreshTokenInfo(
        String sessionId
    ) {
        public Map<String, String> toClaims() {
            return Map.of(
                "sessionId", sessionId,
                "lifeTime", Long.toString(15*24*60*60L)
            );
        }
    }
}
