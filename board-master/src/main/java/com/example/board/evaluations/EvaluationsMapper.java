package com.example.board.evaluations;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.example.board.evaluations.EvaluationsEntities.Place;
import com.example.board.evaluations.EvaluationsEntities.PlaceListCondition;
import com.example.board.evaluations.EvaluationsEntities.PlaceResponse;

@Mapper
public interface EvaluationsMapper {
    void createPlace(Place place);
    Integer getPlaceReviewer(Place place);
    int getPlaceReviewCount(PlaceListCondition condition);
    PlaceResponse getPlaceReview(Integer id);
    List<PlaceResponse> getPlaceReviews(PlaceListCondition condition);
    int modify(Place place);
    int destroy(Place place);
}
