package com.example.board.tokens;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class TokensDTO {
    @Schema(description = "로그인 요청 모델")
    public record LoginRequest(
        @Schema(description = "사용자 아이디", example = "chulsu123")
        @NotBlank
        String username,
        
        @Schema(description = "비밀번호 (영문, 숫자 포함 8자 이상)", example = "pass1234!")
        @NotBlank
        String password
    ) {}

    @Schema(description = "로그인 성공 시 토큰 모델")
    public record TokenPair(
        @Schema(description = "엑세스 토큰", example = "chulsu123")
        @NotBlank 
        String accessToken,
        
        @Schema(description = "리프레시 토큰", example = "pass1234!")
        @NotBlank
        String refreshToken
    ) {}

    @Schema(description = "로그아웃 요청 모델")
    public record LogoutRequest(
        @Schema(description = "토큰 안에 있는 sessionId. 이후 refresh, access 로컬에서 삭제 필요.", example = "550e8400-e29b-41d4-a716-446655440000!")
        @NotBlank
        @Pattern(
            regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$",
            message = "유효하지 않은 sessionId 입니다."
        )
        String sessionId
    ){}

    // token을 생성했을 때, db에 저장하기 위한 
    public record IssuedTokenContext(
        String sessionId,
        int accountId,
        String accessToken,
        String refreshToken
    ){
        public IssuedTokenContext(String sessionId, int accountId) {
            this(sessionId, accountId, null, null);
        }
        public TokensEntities.Session toEntity() {
        return TokensEntities.Session.builder()
            .id(this.sessionId)
            .accountId(this.accountId)
            .accessToken(this.accessToken)
            .refreshToken(this.refreshToken)
            .build();
        }
    }
}
