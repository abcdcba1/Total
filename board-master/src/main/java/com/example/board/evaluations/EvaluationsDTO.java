package com.example.board.evaluations;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.example.board.common.annotations.Santize;
import com.example.board.posts.PostsDTO.PostHeader;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class EvaluationsDTO {
    public record EvaluationCreateRequest (
        @Min(1) @Max(5)
        Integer rating,

        @Schema(description = "내용. 최대 길이 500", example = "내용")
        @NotNull
        @Santize(maxLength = 500)
        String description,
        
        @NotNull
        @Min(-90) @Max(90)
        Double lat,

        @NotNull
        @Min(-180) @Max(180)
        Double lng
    ){

    }

    public record EvaluationPutRequest (
        @Min(1) @Max(5)
        Integer rating,

        @Schema(description = "내용. 최대 길이 500", example = "내용")
        @NotNull
        @Santize(maxLength = 500)
        String description
    ){

    }

    public record EvaluationCreateRequestWrapper (
        Integer rating,
        String description,
        Double lat,
        Double lng,
        @Schema(type = "string", format = "binary")
        MultipartFile placeImage
    ){}

    public record EvaluationPutRequestWrapper (
        Integer rating,
        String description,
        @Schema(type = "string", format = "binary")
        MultipartFile placeImage
    ){}

    public record Place(
        String id,
        Integer rating,
        String description,
        @Schema(description = "장소 이미지 url.")
        String img,
        Double lat,
        Double lng,
        @Schema(description = "탈퇴한 유저의 경우 null.")
        String userId,
        @Schema(description = "작성자 닉네임. 탈퇴한 유저는 빈 문자열.")
        String nickname,
        @Schema(description = "유저 프로필 이미지 url. 탈퇴한 유저는 빈 문자열.")
        String url
    ){
        public static Place from(EvaluationsEntities.PlaceResponse detail, String profileUrl, String placeUrl) {
            boolean isUserDeleted = (detail.getUserId() == null);
            String finalNickname = isUserDeleted ? "" : detail.getNickname();
            String finalProfileUrl = isUserDeleted ? "" : profileUrl;
            String finalUserId = isUserDeleted ? null : String.valueOf(detail.getUserId());

            return new Place(
                String.valueOf(detail.getId()),
                detail.getRating(),
                detail.getDescription(),
                placeUrl,
                detail.getLat(),
                detail.getLng(),
                finalUserId,
                finalNickname,
                finalProfileUrl
            );
        }
    }

    public record PlaceListResponse(
        @Schema(description = "장소 평가 개수")
        int count,
        @ArraySchema(schema = @Schema(implementation = PostHeader.class, description = "장소 평가 목록들"))
        List<Place> evals
    ){}
}
