package com.example.board.comments;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.board.comments.CommentsEntities.ChildComment;
import com.example.board.comments.CommentsEntities.Comment;
import com.example.board.comments.CommentsEntities.CommentDetail;
import com.example.board.comments.CommentsEntities.CommentListCondition;
import com.example.board.comments.CommentsEntities.CommentListResults;

import lombok.RequiredArgsConstructor;
import java.util.*;

@Component
@RequiredArgsConstructor
public class CommentsDBManager {
    private final CommentsMapper commentsMapper;
    @Transactional
    public void rootUpload(Comment comment){
        commentsMapper.addComment(comment);
        commentsMapper.setCommentParant(comment.getId());
    }
    public int childUpload(ChildComment comments) {
        return commentsMapper.addChildComment(comments);
    }

    @Transactional
    public int modify(Comment comment){
        Integer ownerId = commentsMapper.getCommentOwner(comment);
        int reqUserId = comment.getUserId();
        if(ownerId == null) return -1;
        if(ownerId != reqUserId) return 0;
        return commentsMapper.modifyComment(comment);
    }

    @Transactional
    public int markDelete(Comment comment){
        Integer ownerId = commentsMapper.getCommentOwner(comment);
        int reqUserId = comment.getUserId();
        if(ownerId == null) return -1;
        if(ownerId != reqUserId) return 0;
        return commentsMapper.markDeleted(comment.getId());
    }

    @Transactional(readOnly = true)
    public CommentListResults getComments(CommentListCondition condition) {
        int count = commentsMapper.getCommentCountWithPost(condition);
        List<CommentDetail> results = commentsMapper.getCommentListWithPost(condition);
        return CommentListResults.builder()
          .counts(count)
          .results(results)
        .build();
    }
}
