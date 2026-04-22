package com.example.board.comments;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.board.core.auth.jwt.annotations.Auth;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentsController {
    private final CommentsService commentsService;

    @Auth(required=true)
    @Operation(summary = "댓글에 답 댓글 작성")
    @PostMapping("/{commentId:[0-9]+}/comments")
    @CommentsResponses.ChildCommentCreateResponseSpec
    public ResponseEntity<Void> createComment(
        AuthUserDTO authUser,
        @Parameter(description = "댓글 ID", example = "1024") @PathVariable String commentId,
        @Valid @RequestBody CommentsDTO.CommentRequest request
    ){
        String userId = authUser.accountId();
        commentsService.createChildComment(commentId, userId, request.content());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Auth(required=true)
    @Operation(summary = "댓글 수정")
    @PutMapping("/{commentId:[0-9]+}")
    @CommentsResponses.CommentModifyResponseSpec
    public ResponseEntity<Void> postModify(
        AuthUserDTO authUser,
        @Parameter(description = "댓글 ID", example = "1024") @PathVariable String commentId,
        @Valid @RequestBody CommentsDTO.CommentRequest request
    ){
        String userId = authUser.accountId();
        commentsService.modify(commentId, userId, request.content());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


    @Auth(required=true)
    @Operation(summary = "댓글 삭제")
    @DeleteMapping("/{commentId:[0-9]+}")
    @CommentsResponses.CommentDeleteResponseSpec
    public ResponseEntity<Void> postDestory(
        AuthUserDTO authUser,
        @Parameter(description = "댓글 ID", example = "1024") @PathVariable String commentId
    ){
        String userId = authUser.accountId();
        commentsService.destroy(commentId, userId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
