package com.example.board.users;

import java.util.List;

import com.example.board.common.annotations.Santize;
import com.example.board.users.UsersEntities.User;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public class UsersDTO {
    @Schema(description = "프로필 업데이트 요청 모델")
    public record ProfileChangeRequest(
        @Schema(description = "닉네임. 최대 길이 20", example = "chulsu")
        @NotBlank
        @Santize(maxLength = 20)
        String nickname,
        
        @Schema(description = "소개. 최대 길이 256", example = "I am chulsu")
        @NotBlank
        @Santize(maxLength = 256)
        String bio
    ) {}
    @Schema(description = "유저 프로필 기본 응답 모델")
    public record BaseUserProfileResponse(
        String id,
        String username,
        String nickname,
        String bio,
        @Schema(description = "이미지가 없는 경우 공백, 아니면 리소스가 있는 url")
        String url
    ) {
        public static BaseUserProfileResponse from(User user, String profileUrl) {
            return new BaseUserProfileResponse(
                user.getId() + "", 
                user.getUsername(),
                user.getNickname(), 
                user.getBio(), 
                profileUrl
            );
        }
    }

    public record BaseUserListResponse(
        @Schema(description = "유저수")
        int count,
        @ArraySchema(schema = @Schema(implementation = BaseUserProfileResponse.class, description = "글 목록들"))
        List<BaseUserProfileResponse> users
    ){}
}
