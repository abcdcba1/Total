package com.example.board.search;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.board.core.auth.jwt.annotations.Auth;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;
import com.example.board.posts.PostsDTO.PostListByRangeResponse;
import com.example.board.posts.PostsResponses;
import com.example.board.posts.PostsService;
import com.example.board.users.UsersDTO.BaseUserListResponse;
import com.example.board.users.UsersResponses;
import com.example.board.users.UsersService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
    private final UsersService usersService;
    private final PostsService postsService;

    @Auth(required=false)
    @Operation(summary = "유저 이름 기반 검색")
    @GetMapping("/username")
    @UsersResponses.GetUserProfileListResponseSpec
    public ResponseEntity<BaseUserListResponse> usersByUsername(
        AuthUserDTO authUser,
        @Parameter(description = "검색할 유저 이름 키워드. 3자 이상인 경우에만 동작.", example = "chulsu")
        @RequestParam(defaultValue = "chulsu") @Pattern(regexp = "^.{1,15}$")
        String keyword
    ){
        BaseUserListResponse response = usersService.getUsersByUsername(keyword);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Auth(required=false)
    @Operation(summary = "유저 닉네임 기반 검색")
    @GetMapping("/nickname")
    @UsersResponses.GetUserProfileListResponseSpec
    public ResponseEntity<BaseUserListResponse> usersByNickname(
        AuthUserDTO authUser,
        @Parameter(description = "검색할 닉네임 키워드. 3자 이상인 경우에만 동작.", example = "chulsu")
        @RequestParam(defaultValue = "chulsu") @Pattern(regexp = "^.{1,15}$")
        String keyword
    ){
        BaseUserListResponse response = usersService.getUsersByNickname(keyword);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Auth(required=false)
    @Operation(summary = "제목 기반 검색. start 기준으로 start - 1000번 까지 중 조건을 만족하는 것만 얻어온다.")
    @GetMapping("/posts/title")
    @PostsResponses.PostListResponseSpec
    public ResponseEntity<PostListByRangeResponse> getPostsByTitle(
        AuthUserDTO authUser,
        @Parameter(description = "검색할 포스트의 시작 id (미입력 시 마지막 포스트 id)", example = "1000000")
        @RequestParam(required = false) 
        @Min(1) 
        Long start,
        @Parameter(description = "조회할 페이지 번호 (1부터 시작), 최대 99", example = "1")
        @RequestParam(defaultValue = "1") @Pattern(regexp = "^\\d{1,2}$")
        String page,
        @Parameter(description = "페이징 사이즈, 최대 99", example = "5")
        @RequestParam(defaultValue = "5") @Pattern(regexp = "^\\d{1,2}$") 
        String size,
        @Parameter(description = "검색 키워드 (1~12자)", example = "keyword")
        @RequestParam
        @Size(min = 1, max = 12, message = "키워드는 1자 이상 12자 이하로 입력해주세요.")
        String keyword
    ){
        int p = Integer.parseInt(page);
        int s = Integer.parseInt(size);
        PostListByRangeResponse response = postsService.getPosts(
            start, p, s,
            post -> post.getTitle() != null && (!post.isDeleted()) && post.getTitle().contains(keyword)
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @Auth(required=false)
    @Operation(summary = "작성자 닉네임 기반 검색. start 기준으로 start - 1000번 까지 중 조건을 만족하는 것만 얻어온다.")
    @GetMapping("/posts/nickname")
    @PostsResponses.PostListResponseSpec
    public ResponseEntity<PostListByRangeResponse> getPostsByNick(
        AuthUserDTO authUser,
        @Parameter(description = "검색할 포스트의 시작 id (미입력 시 마지막 포스트 id)")
        @RequestParam(required = false) 
        @Min(1) 
        Long start,
        @Parameter(description = "조회할 페이지 번호 (1부터 시작), 최대 99", example = "1")
        @RequestParam(defaultValue = "1") @Pattern(regexp = "^\\d{1,2}$")
        String page,
        @Parameter(description = "페이징 사이즈, 최대 99", example = "5")
        @RequestParam(defaultValue = "5") @Pattern(regexp = "^\\d{1,2}$") 
        String size,
        @Parameter(description = "검색 키워드 (1~20자)", example = "chul")
        @RequestParam
        @Size(min = 1, max = 20, message = "키워드는 1자 이상 20자 이하로 입력해주세요.")
        String keyword
    ){
        int p = Integer.parseInt(page);
        int s = Integer.parseInt(size);
        PostListByRangeResponse response = postsService.getPosts(
            start, p, s,
            post -> post.getNickname() != null && post.getNickname().contains(keyword)
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
