package com.example.board.accounts;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.*;
import java.lang.annotation.*;

import com.example.board.common.exceptions.dto.*;

public class AccountsResponses {

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "201", description = "가입 성공")
    @ApiResponse(responseCode = "400", description = "비밀번호 입력 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "409", description = "아이디가 이미 있는 경우에 오류", content = @Content(schema = @Schema(implementation = BaseErrorSchema.class)))
    public @interface JoinResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "200", description = "중복 체크 성공", content = @Content(schema = @Schema(implementation = AccountsDTO.UsernameCheckResponse.class)))
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    public @interface UsernameCheckResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "204", description = "비밀번호 변경 성공")
    @ApiResponse(responseCode = "400", description = "새로운 비밀번호 입력 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    public @interface PasswordChangeResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "204", description = "계정 삭제 성공")
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    public @interface DeleteAccountResponseSpec {}
}