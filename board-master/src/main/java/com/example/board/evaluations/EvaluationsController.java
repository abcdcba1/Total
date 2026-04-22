package com.example.board.evaluations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.board.common.image.ImageProcessor;
import com.example.board.common.image.ImageUploadPolicy;
import com.example.board.core.auth.jwt.annotations.Auth;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;
import com.example.board.evaluations.EvaluationsDTO.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import java.util.*;

@RestController
@RequestMapping("/api/evaluation")
@RequiredArgsConstructor
public class EvaluationsController {
    private final ImageProcessor imageProcessor;
    private final EvaluationsService evaluationsService;
    
    @Auth(required=true)
    @Operation(
        summary = "장소 평가 등록",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                schema = @Schema(implementation = EvaluationCreateRequestWrapper.class)
            )
        )
    )
    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @EvaluationsResponses.EvaluationsCreateResponseSpec
    public ResponseEntity<Void> placeInfoCreate(
        AuthUserDTO authUser,
        @ModelAttribute @Valid EvaluationCreateRequest request,
        @RequestPart(value = "placeImage", required = false)
        @Schema(type = "string", format = "binary", description = "장소 이미지 (선택 사항)")
        MultipartFile placeImage
    ){
        String id = authUser.accountId();
        ImageUploadPolicy policy = ImageUploadPolicy.builder()
            .maxFileSize(5 * 1024 * 1024L)
            .maxHeight(2048)
            .maxWidth(2048)
            .allowedExtensions(List.of("jpg", "jpeg", "png"))
            .scale(0.5)
            .quality(0.8f)
        .build();
        String placeKey = "";
        if((placeImage != null) && (!placeImage.isEmpty())){
            String uuid = UUID.randomUUID().toString();
            placeKey = String.format("place/%s/place.jpg", uuid);
            imageProcessor.process(placeImage, policy, placeKey);
        }
        evaluationsService.createPlace(request, id, placeKey);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @Auth(required=false)
    @Operation(summary = "장소 평가 목록 조회")
    @GetMapping("")
    @EvaluationsResponses.GetEvaluationListResponseSpec
    public ResponseEntity<PlaceListResponse> getPlaces(
        AuthUserDTO authUser,
        @Parameter(description = "조회할 페이지 번호 (1부터 시작), 최대 999", example = "1")
        @RequestParam(defaultValue = "1") @Pattern(regexp = "^\\d{1,3}$")
        String page,
        @Parameter(description = "페이징 사이즈, 최대 99", example = "5")
        @RequestParam(defaultValue = "5") @Pattern(regexp = "^\\d{1,2}$") 
        String size
    ){
        int p = Integer.parseInt(page);
        int s = Integer.parseInt(size);
        PlaceListResponse response = evaluationsService.getEvals(p, s);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Auth(required=false)
    @Operation(summary = "장소 평가 조회")
    @GetMapping("/{id:[0-9]+}")
    @EvaluationsResponses.GetEvaluationResponseSpec
    public ResponseEntity<Place> getPlace(
        AuthUserDTO authUser,
        @Parameter(description = "장소 평가 ID", example = "1024") @PathVariable String id
    ){
        Place response = evaluationsService.getEval(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @Auth(required=true)
    @Operation(
        summary = "장소 평가 수정",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                schema = @Schema(implementation = EvaluationPutRequestWrapper.class)
            )
        )
    )
    @PutMapping(value = "/{id:[0-9]+}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @EvaluationsResponses.EvaluationsPutResponseSpec
    public ResponseEntity<Void> placeInfoChange(
        AuthUserDTO authUser,
        @Parameter(description = "장소 평가 ID", example = "1024") @PathVariable String id,
        @Parameter(description = "이미지 안 넣었을 때 삭제 여부. true인 경우 삭제. 그렇지 않은 경우 이미지 유지.")
        @RequestParam(defaultValue = "false") 
        boolean imgDelete,
        @ModelAttribute @Valid EvaluationPutRequest request,
        @RequestPart(value = "placeImage", required = false)
        @Schema(type = "string", format = "binary", description = "장소 이미지 (선택 사항). 안 넣은 경우 imgDelete 플래그에 따라 삭제하거나 기존 이미지 유지.")
        MultipartFile placeImage
    ){
        String userId = authUser.accountId();
        ImageUploadPolicy policy = ImageUploadPolicy.builder()
            .maxFileSize(5 * 1024 * 1024L)
            .maxHeight(2048)
            .maxWidth(2048)
            .allowedExtensions(List.of("jpg", "jpeg", "png"))
            .scale(0.5)
            .quality(0.8f)
        .build();
        String placeKey = "";
        if((placeImage != null) && (!placeImage.isEmpty())){
            String uuid = UUID.randomUUID().toString();
            placeKey = String.format("place/%s/place.jpg", uuid);
            imageProcessor.process(placeImage, policy, placeKey);
        }
        evaluationsService.modifyPlace(request, id, userId, placeKey, imgDelete);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Auth(required=true)
    @Operation(summary = "장소 평가 삭제")
    @DeleteMapping("/{id:[0-9]+}")
    @EvaluationsResponses.EvaluationsDeleteResponseSpec
    public ResponseEntity<Void> postDestory(
        AuthUserDTO authUser,
        @Parameter(description = "장소 평가 ID", example = "1024") @PathVariable String id
    ){
        String userId = authUser.accountId();
        evaluationsService.destroy(id, userId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
