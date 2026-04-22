package com.example.board.evaluations;

import java.util.*;
import org.springframework.stereotype.Service;

import com.example.board.common.exceptions.BadRequestException;
import com.example.board.common.exceptions.ForbiddenException;
import com.example.board.common.exceptions.NotFoundException;
import com.example.board.evaluations.EvaluationsDTO.*;
import com.example.board.evaluations.EvaluationsEntities.PlaceResponse;
import com.example.board.evaluations.EvaluationsEntities.PlaceResponseList;
import com.example.board.external_service.storage.Storage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EvaluationsService {
    private final EvaluationsDBManager evaluationsDBManager;
    private final Storage storage;

    public void createPlace(EvaluationCreateRequest request, String userId, String placeKey) {
        EvaluationsEntities.Place place = EvaluationsEntities.Place.builder()
            .userId(Integer.parseInt(userId))
            .rating(request.rating())
            .description(request.description())
            .imgPath(placeKey)
            .lng(request.lng())
            .lat(request.lat())
        .build();
        evaluationsDBManager.createPlace(place);
    }
    
    public PlaceListResponse getEvals(int page, int size) {
        int offset = (page - 1) * size;
        int limit = size;
        if(page <= 0 || size <= 0){
            List<Place> places = new ArrayList<>();
            return new PlaceListResponse(0, places);
        }
        EvaluationsEntities.PlaceListCondition condition = EvaluationsEntities.PlaceListCondition.builder()
            .offset(offset)
            .limit(limit)
        .build();
        PlaceResponseList dbResult = evaluationsDBManager.getPlaces(condition);
        int count = dbResult.getCounts();
        List<PlaceResponse> dbPlaces = dbResult.getResults();
        List<Place> results = dbPlaces.stream()
            .map(item -> {
                String profileUrl = storage.getResourceUrl(item.getUrl());
                String placeUrl = storage.getResourceUrl(item.getImg());
                return Place.from(item, profileUrl, placeUrl);
            })
        .toList();
        return new PlaceListResponse(count, results);
    }

    public Place getEval(String id){
        Integer rId = 0;
        try {
            rId = Integer.parseInt(id);
        } catch (NumberFormatException e) {
            throw new BadRequestException("id", "유효하지 않은 ID 형식이거나 너무 깁니다.");
        }
        PlaceResponse item = evaluationsDBManager.getPlace(rId);
        if(item == null)
            throw new NotFoundException("id", "장소 리뷰가 존재하지 않습니다.");
        String profileUrl = storage.getResourceUrl(item.getUrl());
        String placeUrl = storage.getResourceUrl(item.getImg());
        return Place.from(item, profileUrl, placeUrl);
    }

    public void modifyPlace(EvaluationPutRequest request, String id, String userId, String placeKey, boolean imgDelete) {
        EvaluationsEntities.Place.PlaceBuilder builder = EvaluationsEntities.Place.builder()
            .id(id)
            .userId(Integer.parseInt(userId))
            .rating(request.rating())
        .description(request.description());
        if((!placeKey.equals("")) || imgDelete)
            builder.imgPath(placeKey);
        EvaluationsEntities.Place place = builder.build();
        int flag = evaluationsDBManager.modify(place);
        if(flag == -1)
            throw new NotFoundException("id", "장소 평가를 찾을 수 없습니다.");
        else if(flag == 0)
            throw new ForbiddenException("id", "장소 평가를 수정할 권한이 없습니다.");
    }

    public void destroy(String id, String userId) {
        EvaluationsEntities.Place place = EvaluationsEntities.Place.builder()
            .id(id)
            .userId(Integer.parseInt(userId))
        .build();
        int flag = evaluationsDBManager.destroy(place);
        if(flag == -1)
            throw new NotFoundException("id", "장소 평가를 찾을 수 없습니다.");
        else if(flag == 0)
            throw new ForbiddenException("id", "장소 평가를 삭제할 권한이 없습니다.");
    }
}
