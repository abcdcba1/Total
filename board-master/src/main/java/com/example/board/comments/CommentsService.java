package com.example.board.comments;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.example.board.comments.CommentsDTO.Comment;
import com.example.board.comments.CommentsDTO.CommentListResponse;
import com.example.board.comments.CommentsEntities.CommentDetail;
import com.example.board.comments.CommentsEntities.CommentListResults;
import com.example.board.common.exceptions.*;
import com.example.board.external_service.storage.Storage;
import lombok.RequiredArgsConstructor;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CommentsService {
    private final CommentsDBManager commentsDBManager;
    private final Storage storage;

    public void createRootComment(String postId, String userId, String content){
        try {
            CommentsEntities.Comment comments = CommentsEntities.Comment.builder()
                .userId(Integer.parseInt(userId))
                .postId(postId)
                .content(content)
            .build();
            commentsDBManager.rootUpload(comments);
        } catch (DataIntegrityViolationException e) {
            throw new NotFoundException("postId", "글을 찾을 수 없습니다.");
        }
    }

    public void createChildComment(String commentId, String userId, String content){
        try {
            CommentsEntities.ChildComment comments = CommentsEntities.ChildComment.builder()
                .userId(Integer.parseInt(userId))
                .parentId(commentId)
                .content(content)
            .build();
            int addCount = commentsDBManager.childUpload(comments);
            if(addCount == 0)
                throw new BadRequestException("commentId", "자식 댓글에 자식을 생성할 수 없습니다.");
        } catch (DataIntegrityViolationException e) {
            throw new NotFoundException("commentId", "댓글을 찾을 수 없습니다.");
        }
    }

    public void modify(String originalId, String userId, String content){
         CommentsEntities.Comment comments = CommentsEntities.Comment.builder()
            .id(originalId)
            .userId(Integer.parseInt(userId))
            .content(content)
        .build();
        int flag = commentsDBManager.modify(comments);
        if(flag == -1)
            throw new NotFoundException("commentId", "댓글을 찾을 수 없습니다.");
        else if(flag == 0)
            throw new ForbiddenException("comment", "댓글을 수정할 권한이 없습니다.");
    }

    public void destroy(String originalId, String userId){
         CommentsEntities.Comment comments = CommentsEntities.Comment.builder()
            .id(originalId)
            .userId(Integer.parseInt(userId))
        .build();

        int flag = commentsDBManager.markDelete(comments);
        if(flag == -1)
            throw new NotFoundException("commentId", "댓글을 찾을 수 없습니다.");
        else if(flag == 0)
            throw new ForbiddenException("comment", "댓글을 삭제할 권한이 없습니다.");
    }

    public CommentListResponse getComments(String postId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        int limit = size;
        if(page <= 0 || size <= 0) {
            List<Comment> comments = new ArrayList<>();
            return new CommentListResponse(0, comments);
        }
        CommentsEntities.CommentListCondition condition = CommentsEntities.CommentListCondition.builder()
            .postId(postId)
            .offset(offset)
            .limit(limit)
        .build();
        CommentListResults dbResult = commentsDBManager.getComments(condition);
        int count = dbResult.getCounts();
        List<CommentDetail> dbComments = dbResult.getResults();

        // 정렬
        dbComments = dbComments.stream()
            .sorted(
                Comparator.comparing(
                    CommentDetail::getParentId, Comparator.reverseOrder()
                ).thenComparing(CommentDetail::getId)
            )
        .toList();
        
        List<Comment> comments = dbComments.stream()
            .map(item -> {
                String profileUrl = storage.getResourceUrl(item.getUrl());
                return Comment.from(item, profileUrl);
            })
        .toList();
        return new CommentListResponse(count, comments);
    }
}
