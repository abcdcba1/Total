package com.example.board.accounts;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountsEntities {
    @Getter
    public static class Account {
        @Setter
        private int id;

        private String username;
        private String password;
        private String email;

        @Builder
        public Account(int id, String username, String password, String email){
            this.id = id;
            this.username = username;
            this.password = password;
            this.email = email;
        }
    }

    @Getter
    public static class User {
        private int id;
        private String nickname;
        private String bio = "";
        private String url = "";

        @Builder
        public User(int id, String nickname){
            this.id = id;
            this.nickname = nickname;
        }
    }
    
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicLogin {
        private int id;
        private String password;
    }
}
