package com.example.board.evaluations;

import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.board.evaluations.EvaluationsEntities.Place;
import com.example.board.evaluations.EvaluationsEntities.PlaceListCondition;
import com.example.board.evaluations.EvaluationsEntities.PlaceResponse;
import com.example.board.evaluations.EvaluationsEntities.PlaceResponseList;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EvaluationsDBManager {
    private final EvaluationsMapper evalMapper;

    public void createPlace(Place place) {
        evalMapper.createPlace(place);
    }

    @Transactional(readOnly = true)
    public PlaceResponseList getPlaces(PlaceListCondition condition) {
        int count = evalMapper.getPlaceReviewCount(condition);
        List<PlaceResponse> results = evalMapper.getPlaceReviews(condition);
        return PlaceResponseList.builder()
          .counts(count)
          .results(results)
        .build();
    }

    @Transactional
    public int destroy(Place place) {
        Integer ownerId = evalMapper.getPlaceReviewer(place);
        int reqUserId = place.getUserId();
        if(ownerId == null) return -1;
        if(ownerId != reqUserId) return 0;
        return evalMapper.destroy(place);
    }

    @Transactional
    public int modify(Place place) {
        Integer ownerId = evalMapper.getPlaceReviewer(place);
        int reqUserId = place.getUserId();
        if(ownerId == null) return -1;
        if(ownerId != reqUserId) return 0;
        return evalMapper.modify(place);
    }

    public PlaceResponse getPlace(Integer id) {
        return evalMapper.getPlaceReview(id);
    }
}
