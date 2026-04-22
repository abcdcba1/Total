package com.example.board.comments;
import com.example.board.common.annotations.Santize;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.*;

public class CommentsDTO {

    public record CommentRequest(
        @Schema(description = "content. 최대 길이 500", example = "I am chulsu")
        @NotNull
        @Santize(maxLength = 500, mode = Santize.Mode.STRICT)
        String content
    ){}

    public record Comment(
        String id,
        @Schema(description = "댓글의 부모 Id, 답 댓글이 아닌 경우 id 값과 같음.")
        String parentId,
        String postId,
        String content,
        String createdAt,
        @Schema(description = "작성자 닉네임. 탈퇴한 유저는 빈 문자열.")
        String nickname,
        @Schema(description = "이미지 url. 탈퇴한 유저는 빈 문자열.")
        String url,
        @Schema(description = "탈퇴한 유저의 경우 null.")
        String userId,
        @Schema(description = "삭제 여부")
        boolean isDeleted
    ){
        public static Comment from(CommentsEntities.CommentDetail detail, String profileUrl) {
            boolean isUserDeleted = (detail.getUserId() == null);
            String finalNickname = isUserDeleted ? "" : detail.getNickname();
            String finalUrl = isUserDeleted ? "" : profileUrl;
            String finalUserId = isUserDeleted ? null : String.valueOf(detail.getUserId());

            String finalContent = detail.isDeleted() ? "삭제된 댓글입니다." : detail.getContent();

            String finalCreatedAt = (detail.getCreatedAt() != null)
                ? detail.getCreatedAt().toInstant().toString()
                : "";

            return new Comment(
                String.valueOf(detail.getId()),
                String.valueOf(detail.getParentId()),
                String.valueOf(detail.getPostId()),
                finalContent,
                finalCreatedAt,
                finalNickname,
                finalUrl,
                finalUserId,
                detail.isDeleted()
            );
        }
    }

    public record CommentListResponse(
        @Schema(description = "댓글 개수")
        int count,
        @ArraySchema(schema = @Schema(implementation = Comment.class, description = "댓글 목록들"))
        List<Comment> comments
    ) {}
}
