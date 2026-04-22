package com.example.board.evaluations;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

import com.example.board.common.exceptions.BadRequestException;

import lombok.AccessLevel;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EvaluationsEntities {
    @Getter
    public static class Place {
        private Integer id;
        private Integer userId; 
        private Integer rating;
        private String description;
        private String imgPath; 
        private Double lng;
        private Double lat;

        @Builder
        public Place(String id, int userId, int rating, String description, String imgPath, double lng, double lat){
            try {
                if(id != null)
                    this.id = Integer.parseInt(id);
            } catch (NumberFormatException e) {
                throw new BadRequestException("id", "유효하지 않은 ID 형식이거나 너무 깁니다.");
            }
            this.userId = userId;
            this.rating = rating;
            this.description = description;
            this.imgPath = imgPath;
            this.lng = lng;
            this.lat = lat;
        }
    }

    @Getter
    public static class PlaceResponse {
        private Long id;
        private Long userId;
        private String nickname;
        private String url;
        private Integer rating;
        private String description;
        private String img;
        private Double lat;
        private Double lng;
    }

    @Getter
    public static class PlaceResponseList {
        private int counts;
        private List<PlaceResponse> results;

        @Builder
        public PlaceResponseList(int counts, List<PlaceResponse> results) {
            this.counts = counts;
            this.results = results;
        }
    }

    @Getter
    public static class PlaceListCondition {
        private int offset;
        private int limit;
        private String condition;
        private String keyword;

        @Builder
        public PlaceListCondition(int offset, int limit, String condition, String keyword) {
            this.offset = offset;
            this.limit = limit;
            this.condition = condition;
            this.keyword = keyword;
        }
    }
}
