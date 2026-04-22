package com.example.board.accounts;

import com.example.board.common.annotations.Santize;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public class AccountsDTO {
    // 회원가입 요청
    @Schema(description = "회원가입 요청 모델")
    public record JoinRequest(
        @Schema(description = "사용자 아이디. 최대 길이 20", example = "chulsu123")
        @NotBlank 
        @Santize(maxLength = 20)
        String username,
        
        @Schema(description = "비밀번호 (영문, 숫자 8자 이상 20자 이하)", example = "pass1234")
        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9]{8,20}$")
        String password,
        
        @Schema(description = "이메일 주소", example = "chulsu@example.com")
        @Email 
        @NotBlank
        @Size(min = 4, max = 80)
        String email,

        @Schema(description = "닉네임. 최대 길이 20", example = "hong")
        @NotBlank 
        @Santize(maxLength = 20)
        String nickname
    ) {}

    @Schema(description = "아이디 중복 체크 요청 모델")
    public record UsernameCheckRequest(
        @Schema(description = "아이디", example = "chulsu123")
        @NotBlank 
        @Size(min = 4, max = 20) 
        String username
    ) {}

    @Schema(description = "username 중복 체크 응답 모델")
    public record UsernameCheckResponse(
        @Schema(description = "username이 있으면 true, 없으면 false", example = "true")
        boolean exist
    ) {}

    @Schema(description = "비밀번호 변경 모델")
    public record PasswordChangeRequest(
        @NotBlank
        String oldPassword,
        
        @Schema(description = "비밀번호 (영문, 숫자 8자 이상 20자 이하)", example = "pass1234")
        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9]{8,20}$")
        String newPassword
    ) {}

    @Schema(description = "계정 삭제 모델")
    public record AccountDeleteRequest(
        @NotBlank
        String password
    ) {}
}
