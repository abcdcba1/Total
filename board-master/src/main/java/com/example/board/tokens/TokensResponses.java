package com.example.board.tokens;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.example.board.common.exceptions.dto.*;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

public class TokensResponses {
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "200", description = "로그인 성공", content = @Content(schema = @Schema(implementation = TokensDTO.TokenPair.class)))
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "로그인 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    public @interface loginSuccessResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "200", description = "토큰 리프레시 성공", content = @Content(schema = @Schema(implementation = TokensDTO.TokenPair.class)))
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "유효하지 않은 세션이거나 인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    public @interface tokenRefreshSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "204", description = "로그아웃 성공")
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    @ApiResponse(responseCode = "403", description = "권한이 없음", content = @Content(schema = @Schema(implementation = BaseErrorSchema.class)))
    public @interface logoutResponseSpec {}
}
