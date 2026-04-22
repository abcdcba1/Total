package com.example.board.tokens;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.AccessLevel;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TokensEntities {
    @Getter
    public static class Session {
        @Setter
        private String id;

        private int accountId;
        private String accessToken;
        private String refreshToken;

        @Builder
        public Session(String id, int accountId, String accessToken, String refreshToken){
            this.id = id;
            this.accountId = accountId;
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }
    }
    
}
