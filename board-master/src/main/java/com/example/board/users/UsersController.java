package com.example.board.users;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.board.common.annotations.ImageParam;
import com.example.board.common.image.ImageProcessor;
import com.example.board.common.image.ImageUploadPolicy;
import com.example.board.core.auth.jwt.annotations.Auth;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;
import com.example.board.users.UsersDTO.BaseUserProfileResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import java.util.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UsersController {
    private final UsersService usersService;
    private final ImageProcessor imageProcessor;
    
    @Auth(required=true)
    @GetMapping("/me/profile")
    @UsersResponses.GetMyProfileResponseSpec
    public ResponseEntity<BaseUserProfileResponse> getMyProfile(AuthUserDTO authUser){
        String id = authUser.accountId();
        BaseUserProfileResponse response = usersService.userProfileGetById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
    @Auth(required=true)
    @PutMapping("/me/profile")
    @UsersResponses.MyProfileChangeResponseSpec
    public ResponseEntity<Void> myProfileChange(
        AuthUserDTO authUser,
        @Valid @RequestBody UsersDTO.ProfileChangeRequest request
    ){
        String id = authUser.accountId();
        usersService.userProfileUpdate(id, request.nickname(), request.bio());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Auth(required=true)
    @PostMapping(value = "/me/profileImage", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @UsersResponses.MyProfileImageChangeResponseSpec
    public ResponseEntity<Void> myProfileImageChange(
        AuthUserDTO authUser,
        @ImageParam(description="프로필 이미지") @RequestParam(required = false) 
        MultipartFile file
    ){
        String id = authUser.accountId();
        ImageUploadPolicy policy = ImageUploadPolicy.builder()
            .maxFileSize(5 * 1024 * 1024L)
            .maxHeight(5000)
            .maxWidth(5000)
            .allowedExtensions(List.of("jpg", "jpeg", "png"))
            .scale(0.5)
            .quality(0.8f)
        .build();
            
        String profileKey = "";
        if((file != null) && (!file.isEmpty())){
            String uuid = UUID.randomUUID().toString();
            profileKey = String.format("profile/%s/profile.jpg", uuid);
            imageProcessor.process(file, policy, profileKey);
        }
        usersService.userProfileImageUpdate(id, profileKey);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Auth(required=false)
    @Operation(summary = "유저 상세 조회 by ID")
    @GetMapping("/id/{userId:[0-9]+}")
    @UsersResponses.GetUserProfileResponseSpec
    public ResponseEntity<BaseUserProfileResponse> getUserProfileById(
        @PathVariable String userId
    ){
        BaseUserProfileResponse response = usersService.userProfileGetById(userId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Auth(required=false)
    @Operation(summary = "유저 상세 조회 by username")
    @GetMapping("/username/{username:@.{1,20}}")
    @UsersResponses.GetUserProfileResponseSpec
    public ResponseEntity<BaseUserProfileResponse> getUserProfileByUsername(
        @Parameter(name = "username", description = "유저네임 (반드시 @로 시작해야 함, 최대 20자)", example = "@gildong")
        @PathVariable String username
    ){
        String searchUsername = username.substring(1);
        BaseUserProfileResponse response = usersService.userProfileGetByUsername(searchUsername);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
