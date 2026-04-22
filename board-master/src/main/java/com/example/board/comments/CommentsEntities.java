package com.example.board.comments;
import java.time.OffsetDateTime;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.*;

import com.example.board.common.exceptions.BadRequestException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CommentsEntities {
    @Getter
    public static class Comment {
        @Setter
        private long id;
        private int userId;
        private long postId;
        private String content;

        @Builder
        public Comment(String id, int userId, String postId, String content){
            try {
                if(id != null)
                    this.id = Long.parseLong(id);
            } catch (NumberFormatException e) {
                throw new BadRequestException("commentId", "유효하지 않은 ID 형식이거나 너무 깁니다.");
            }
            try {
                if(postId != null)
                    this.postId = Long.parseLong(postId);
            } catch (NumberFormatException e) {
                throw new BadRequestException("commentId", "유효하지 않은 ID 형식이거나 너무 깁니다.");
            }
            this.userId = userId;
            this.content = content;
        }
    }

    @Getter
    public static class ChildComment {
        @Setter
        private long id;
        private long parentId;
        private int userId;
        private long postId;
        private String content;

        @Builder
        public ChildComment(long id, String parentId, int userId, String postId, String content){
            try {
                if(parentId != null)
                    this.parentId = Long.parseLong(parentId);
            } catch (NumberFormatException e) {
                throw new BadRequestException("parentId", "유효하지 않은 ID 형식이거나 너무 깁니다.");
            }
            try {
                if(postId != null)
                    this.postId = Long.parseLong(postId);
            } catch (NumberFormatException e) {
                throw new BadRequestException("parentId", "유효하지 않은 ID 형식이거나 너무 깁니다.");
            }
            this.id = id;
            this.userId = userId;            
            this.content = content;
        }
    }

    @Getter
    public static class CommentListCondition {
        private int offset;
        private int limit;
        private long postId;
        private int userId;

        @Builder
        public CommentListCondition(int offset, int limit, String postId, int userId) {
            try {
                if(postId != null)
                    this.postId = Long.parseLong(postId);
            } catch (NumberFormatException e) {
                throw new BadRequestException("parentId", "유효하지 않은 ID 형식이거나 너무 깁니다.");
            }
            this.offset = offset;
            this.limit = limit;
            this.userId = userId;
        }
    }

    @Getter
    public static class CommentDetail {
        private Long id;
        private Long parentId;
        private Long postId;
        private String content;
        private OffsetDateTime createdAt;
        private boolean isDeleted;
        private Long userId; 
        private String nickname;
        private String url;
    }

    @Getter
    public static class CommentListResults {
        private int counts;
        private List<CommentDetail> results;

        @Builder
        public CommentListResults(int counts, List<CommentDetail> results) {
            this.counts = counts;
            this.results = results;
        }
    }
}
