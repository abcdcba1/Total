package com.example.board.users;

import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UsersEntities {
    @Getter
    public static class User {
        @Setter
        private int id;
        private String username;
        private String url;
        private String bio;
        private String nickname;

        @Builder
        public User(int id, String username, String url, String bio, String nickname){
            this.id = id;
            this.username = username;
            this.url = url;
            this.bio = bio;
            this.nickname = nickname;
        }
    }

    @Getter
    public static class UserCondition {
        private Integer id;
        private String username;

        @Builder
        public UserCondition(Integer id, String username) {
            this.id = id;
            this.username = username;
        }
    }

    @Getter
    public static class UserSearchCondition {
        private String username;
        private String nickname;

        @Builder
        public UserSearchCondition(String username, String nickname) {
            this.username = username;
            this.nickname = nickname;
        }
    }

    @Getter
    public static class UserDetailListResults {
        private int counts;
        private List<User> results;

        @Builder
        public UserDetailListResults(int counts, List<User> results) {
            this.counts = counts;
            this.results = results;
        }
    }
}
