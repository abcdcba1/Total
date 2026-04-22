package com.example.board.comments;
import java.lang.annotation.*;
import com.example.board.common.exceptions.dto.*;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

public class CommentsResponses {
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "201", description = "답 댓글 추가 성공")
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    @ApiResponse(responseCode = "404", description = "댓글을 찾지 못함", content = @Content(schema = @Schema(implementation = BaseErrorSchema.class)))
    public @interface ChildCommentCreateResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "204", description = "댓글 수정 성공")
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    @ApiResponse(responseCode = "403", description = "권한이 없음", content = @Content(schema = @Schema(implementation = BaseErrorSchema.class)))
    public @interface CommentModifyResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "204", description = "댓글 삭제 성공")
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    @ApiResponse(responseCode = "403", description = "권한이 없음", content = @Content(schema = @Schema(implementation = BaseErrorSchema.class)))
    public @interface CommentDeleteResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "200", description = "댓글 조회 성공", content = @Content(schema = @Schema(implementation = CommentsDTO.CommentListResponse.class)))
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    public @interface CommentListResponseSpec {}
}
