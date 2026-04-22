package com.example.board.posts;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.board.comments.CommentsDTO;
import com.example.board.comments.CommentsDTO.CommentListResponse;
import com.example.board.comments.CommentsResponses;
import com.example.board.comments.CommentsService;
import com.example.board.common.annotations.ImageParam;
import com.example.board.common.image.ImageProcessor;
import com.example.board.common.image.ImageUploadPolicy;
import com.example.board.core.auth.jwt.annotations.Auth;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;
import com.example.board.posts.PostsDTO.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import java.util.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostsController {
    private final ImageProcessor imageProcessor;
    private final PostsService postsService;
    private final CommentsService commentsService;

    @Auth(required=true)
    @Operation(summary = "포스트 에디터에서 이미지 업로드", description = "에디터에서 이미지를 업로드 하면, 이미지의 url을 리턴합니다.")
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PostsResponses.PostImageUploadResponseSpec
    public ResponseEntity<PostImageUploadResponse> myProfileImageChange(
        AuthUserDTO authUser,
        @ImageParam(description="포스트에 올릴 이미지") @RequestParam(required = true) 
        MultipartFile file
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
        String uuid = UUID.randomUUID().toString();
        String boardKey = String.format("users/%s/boards/%s.jpg", id, uuid);
        String uploadedUrl = imageProcessor.process(file, policy, boardKey);
        PostImageUploadResponse response = new PostImageUploadResponse(uploadedUrl);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    
    @Auth(required=true)
    @Operation(summary = "포스트 업로드", description = "포스트를 업로드 합니다. root는 원 글을, child는 자식 글을 의미합니다.")
    @PostMapping(value = "/root")
    @PostsResponses.PostUploadResponseSpec
    public ResponseEntity<Void> postUpload(
        AuthUserDTO authUser,
        @Valid @RequestBody PostsDTO.PostUploadRequest request
    ){
        String id = authUser.accountId();
        postsService.rootUpload(id, request.title(), request.html());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Auth(required=true)
    @Operation(summary = "자식 포스트 업로드", description = "포스트를 업로드 합니다. root는 원 글을, child는 자식 글을 의미합니다.")
    @PostMapping("/{postId:[0-9]+}/child")
    @PostsResponses.PostUploadResponseSpec
    public ResponseEntity<Void> childPostUpload(
        AuthUserDTO authUser,
        @Parameter(description = "부모 게시글 ID", example = "1024") @PathVariable String postId,
        @Valid @RequestBody PostsDTO.PostUploadRequest request
    ){
        String userId = authUser.accountId();
        postsService.childUpload(postId, userId, request.title(), request.html());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Auth(required=true)
    @Operation(summary = "포스트 수정")
    @PutMapping("/{postId:[0-9]+}")
    @PostsResponses.PostModifyResponseSpec
    public ResponseEntity<Void> postModify(
        AuthUserDTO authUser,
        @Parameter(description = "포스트 ID", example = "1024") @PathVariable String postId,
        @Valid @RequestBody PostsDTO.PostUploadRequest request
    ){
        String userId = authUser.accountId();
        postsService.modify(postId, userId, request.title(), request.html());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


    @Auth(required=true)
    @Operation(summary = "포스트 삭제")
    @DeleteMapping("/{postId:[0-9]+}")
    @PostsResponses.PostDeleteResponseSpec
    public ResponseEntity<Void> postDestory(
        AuthUserDTO authUser,
        @Parameter(description = "포스트 ID", example = "1024") @PathVariable String postId
    ){
        String userId = authUser.accountId();
        postsService.destroy(postId, userId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Auth(required=true)
    @Operation(summary = "포스트에 댓글 작성")
    @PostMapping("/{postId:[0-9]+}/comments")
    @PostsResponses.CommentCreateResponseSpec
    public ResponseEntity<Void> createComment(
        AuthUserDTO authUser,
        @Parameter(description = "포스트 ID", example = "1024") @PathVariable String postId,
        @Valid @RequestBody CommentsDTO.CommentRequest request
    ){
        String userId = authUser.accountId();
        commentsService.createRootComment(postId, userId, request.content());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @Auth(required=false)
    @Operation(summary = "게시글 목록 조회")
    @GetMapping("")
    @PostsResponses.PostListResponseSpec
    public ResponseEntity<PostListResponse> posts(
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
        PostListResponse response = postsService.getPosts(p, s);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Auth(required=false)
    @Operation(summary = "글 상세 조회")
    @GetMapping("/{postId:[0-9]+}")
    @PostsResponses.PostResponseSpec
    public ResponseEntity<PostDetailResponse> viewComment(
        AuthUserDTO authUser,
        @Parameter(description = "포스트 ID", example = "1024") @PathVariable String postId
    ){
        PostDetailResponse response = postsService.getPost(postId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
    @Auth(required=false)
    @Operation(summary = "댓글 조회")
    @GetMapping("/{postId:[0-9]+}/comments")
    @CommentsResponses.CommentListResponseSpec
    public ResponseEntity<CommentListResponse> viewComment(
        AuthUserDTO authUser,
        @Parameter(description = "포스트 ID", example = "1024") @PathVariable String postId,
        @Parameter(description = "조회할 페이지 번호 (1부터 시작), 최대 999", example = "1")
        @RequestParam(defaultValue = "1") @Pattern(regexp = "^\\d{1,3}$")
        String page,
        @Parameter(description = "페이징 사이즈, 최대 99", example = "5")
        @RequestParam(defaultValue = "5") @Pattern(regexp = "^\\d{1,2}$") 
        String size
    ){
        int p = Integer.parseInt(page);
        int s = Integer.parseInt(size);
        CommentListResponse response = commentsService.getComments(postId, p, s);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
