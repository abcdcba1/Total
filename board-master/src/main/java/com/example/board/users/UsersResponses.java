package com.example.board.users;
import java.lang.annotation.*;
import com.example.board.common.exceptions.dto.*;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

public class UsersResponses {
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "204", description = "프로필 변경 성공")
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    public @interface MyProfileChangeResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "200", description = "내 프로필 조회 성공", content = @Content(schema = @Schema(implementation = UsersDTO.BaseUserProfileResponse.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    public @interface GetMyProfileResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "200", description = "프로필 조회 성공", content = @Content(schema = @Schema(implementation = UsersDTO.BaseUserProfileResponse.class)))
    @ApiResponse(responseCode = "404", description = "유저를 찾지 못함", content = @Content(schema = @Schema(implementation = BaseErrorSchema.class)))
    public @interface GetUserProfileResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "204", description = "내 프로필 이미지 변경 성공")
    @ApiResponse(responseCode = "400", description = "유효하지 않은 파일인 경우", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    public @interface MyProfileImageChangeResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "200", description = "유저 목록 조회 성공", content = @Content(schema = @Schema(implementation = UsersDTO.BaseUserListResponse.class)))
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    public @interface GetUserProfileListResponseSpec {}
}
