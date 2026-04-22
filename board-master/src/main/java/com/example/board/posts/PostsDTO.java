package com.example.board.posts;
import java.util.List;
import com.example.board.common.annotations.Santize;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public class PostsDTO {

    public record PostUploadRequest(
        @Schema(description = "제목. 최대 길이 100", example = "제목")
        @NotNull
        @Santize(maxLength = 100)
        String title,
        
        @Schema(description = "html. 최대 길이 50000", example = "I am chulsu")
        @NotNull
        @Santize(maxLength = 50000, mode = Santize.Mode.HTML)
        String html
    ){}

    @Schema(description = "포스트 이미지 업로드 성공 시 응답 모델")
    public record PostImageUploadResponse(
        @Schema(description = "이미지 url")
        String url
    ) {}

    public record PostHeader(
        String id,
        @Schema(description = "포스트의 부모 Id, 답 포스트가 아닌 경우 id 값과 같음.")
        String parentId,
        String title,
        String createdAt,
        @Schema(description = "탈퇴한 유저의 경우 null.")
        String userId,
        @Schema(description = "작성자 닉네임. 탈퇴한 유저는 빈 문자열.")
        String nickname,
        @Schema(description = "이미지 url. 탈퇴한 유저는 빈 문자열.")
        String url,
        @Schema(description = "삭제 여부")
        boolean isDeleted
    ){
        public static PostHeader from(PostsEntities.PostHeaderDetail detail, String profileUrl) {
            boolean isUserDeleted = (detail.getUserId() == null);
            String finalNickname = isUserDeleted ? "" : detail.getNickname();
            String finalUrl = isUserDeleted ? "" : profileUrl;
            String finalUserId = isUserDeleted ? null : String.valueOf(detail.getUserId());
            String finaltitle = detail.isDeleted() ? "삭제된 글입니다." : detail.getTitle();

            String finalCreatedAt = (detail.getCreatedAt() != null)
                ? detail.getCreatedAt().toInstant().toString()
                : "";

            return new PostHeader(
                String.valueOf(detail.getId()),
                String.valueOf(detail.getParentId()),
                finaltitle,
                finalCreatedAt,
                finalUserId,
                finalNickname,
                finalUrl,
                detail.isDeleted()
            );
        }
    }

    public record PostListResponse(
        @Schema(description = "글 개수")
        int count,
        @ArraySchema(schema = @Schema(implementation = PostHeader.class, description = "글 목록들"))
        List<PostHeader> posts
    ){}

    public record PostListByRangeResponse(
        @Schema(description = "글 개수")
        int count,
        @Schema(description = "다음 검색 시작 위치. 없으면 0")
        String nextStart,
        @ArraySchema(schema = @Schema(implementation = PostHeader.class, description = "글 목록들"))
        List<PostHeader> posts
    ){}
    
    public record PostDetailResponse(
        String id,
        @Schema(description = "포스트의 부모 Id, 답 포스트가 아닌 경우 id 값과 같음.")
        String parentId,
        String title,
        @Schema(description = "편집기에 로딩할 html")
        String html,
        String content,
        String createdAt,
        @Schema(description = "탈퇴한 유저의 경우 null.")
        String userId,
        @Schema(description = "작성자 닉네임. 탈퇴한 유저는 빈 문자열.")
        String nickname,
        @Schema(description = "이미지 url. 탈퇴한 유저는 빈 문자열.")
        String url,
        @Schema(description = "삭제 여부")
        boolean isDeleted
    ){
        public static PostDetailResponse from(PostsEntities.PostDetail detail, String profileUrl) {
            boolean isUserDeleted = (detail.getUserId() == null);
            String finalNickname = isUserDeleted ? "" : profileUrl;
            String finalUrl = isUserDeleted ? "" : detail.getUrl();
            String finalUserId = isUserDeleted ? null : String.valueOf(detail.getUserId());
            String finaltitle = detail.isDeleted() ? "삭제된 글입니다." : detail.getTitle();
            String finalHtml = detail.isDeleted() ? "" : detail.getHtml();
            String finalContent = detail.isDeleted() ? "" : detail.getContent();

            String finalCreatedAt = (detail.getCreatedAt() != null)
                ? detail.getCreatedAt().toInstant().toString()
                : "";

            return new PostDetailResponse(
                String.valueOf(detail.getId()),
                String.valueOf(detail.getParentId()),
                finaltitle,
                finalHtml,
                finalContent,
                finalCreatedAt,
                finalUserId,
                finalNickname,
                finalUrl,
                detail.isDeleted()
            );
        }
    }
}
