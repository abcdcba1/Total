package com.example.board.comments;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import com.example.board.comments.CommentsEntities.*;

@Mapper
public interface CommentsMapper {
    void addComment(Comment comment);
    void setCommentParant(long id);
    int addChildComment(ChildComment comment);
    Integer getCommentOwner(Comment comment);
    int modifyComment(Comment comment);
    int markDeleted(long id);
    int getCommentCountWithPost(CommentListCondition condition);
    List<CommentDetail> getCommentListWithPost(CommentListCondition condition);
}
