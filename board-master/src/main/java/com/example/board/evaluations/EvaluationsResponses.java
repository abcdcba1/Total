package com.example.board.evaluations;
import java.lang.annotation.*;
import com.example.board.common.exceptions.dto.*;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

public class EvaluationsResponses {
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "201", description = "장소 리뷰 업로드 성공")
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    public @interface EvaluationsCreateResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "200", description = "장소 리뷰 목록 조회 성공", content = @Content(schema = @Schema(implementation = EvaluationsDTO.PlaceListResponse.class)))
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    public @interface GetEvaluationListResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "200", description = "장소 리뷰 조회 성공", content = @Content(schema = @Schema(implementation = EvaluationsDTO.Place.class)))
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    public @interface GetEvaluationResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "204", description = "장소 리뷰 삭제 성공")
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    @ApiResponse(responseCode = "403", description = "권한이 없음", content = @Content(schema = @Schema(implementation = BaseErrorSchema.class)))
    public @interface EvaluationsPutResponseSpec {}

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "204", description = "장소 리뷰 삭제 성공")
    @ApiResponse(responseCode = "400", description = "입력값 오류", content = @Content(schema = @Schema(implementation = BadRequestErrorSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(schema = @Schema(implementation = AuthErrorSchema.class)))
    @ApiResponse(responseCode = "403", description = "권한이 없음", content = @Content(schema = @Schema(implementation = BaseErrorSchema.class)))
    public @interface EvaluationsDeleteResponseSpec {}
}

