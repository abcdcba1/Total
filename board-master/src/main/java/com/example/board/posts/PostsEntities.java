package com.example.board.posts;

import java.time.OffsetDateTime;
import java.util.List;

import com.example.board.common.exceptions.BadRequestException;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PostsEntities {
    @Getter
    public static class RootPost {
        @Setter
        private long id;
        private int userId;
        private String title;
        private String html;
        private String content;

        @Builder
        public RootPost(String id, int userId, String title, String html, String content){
            try {
                if(id != null)
                    this.id = Long.parseLong(id);
            } catch (NumberFormatException e) {
                throw new BadRequestException("postId", "유효하지 않은 ID 형식이거나 너무 깁니다.");
            }
            this.userId = userId;
            this.title = title;
            this.html = html;
            this.content = content;
        }
    }

    @Getter
    public static class ChildPost{
        @Setter
        private long id;
        private long parentId;
        private int userId;
        private String title;
        private String html;
        private String content;

        @Builder
        public ChildPost(long id, String parentId, int userId, String title, String html, String content){
            try {
                if(parentId != null)
                    this.parentId = Long.parseLong(parentId);
            } catch (NumberFormatException e) {
                throw new BadRequestException("parentId", "유효하지 않은 ID 형식이거나 너무 깁니다.");
            }
            this.userId = userId;
            this.title = title;
            this.html = html;
            this.content = content;
        }
    }

    @Getter
    public static class PostListCondition {
        private int offset;
        private int limit;
        private String condition;
        private String keyword;

        @Builder
        public PostListCondition(int offset, int limit, String condition, String keyword) {
            this.offset = offset;
            this.limit = limit;
            this.condition = condition;
            this.keyword = keyword;
        }
    }

    @Getter
    public static class PostListRange {
        private Long e;
        private Integer limit;

        @Builder
        public PostListRange(Long e, Integer limit) {
            this.limit = limit;
            if(this.e != null){
                this.e = Math.min(e, 1);
            }
        }
    }

    
    @Getter
    public static class PostHeaderDetail {
        private Long id;
        private Long parentId;
        private String title;
        private OffsetDateTime createdAt;
        private boolean isDeleted;
        private Long userId; 
        private String nickname;
        private String url;
    }

    @Getter
    public static class PostHeaderDetailListResults {
        private int counts;
        private List<PostHeaderDetail> results;

        @Builder
        public PostHeaderDetailListResults(int counts, List<PostHeaderDetail> results) {
            this.counts = counts;
            this.results = results;
        }
    }

    @Getter
    public static class PostDetail {
        private Long id;
        private String content;
        private String html;
        private Long parentId;
        private String title;
        private OffsetDateTime createdAt;
        private boolean isDeleted;
        private Long userId; 
        private String nickname;
        private String url;
    }
}
