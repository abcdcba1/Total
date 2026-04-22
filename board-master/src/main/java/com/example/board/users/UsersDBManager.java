package com.example.board.users;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.example.board.users.UsersEntities.User;
import com.example.board.users.UsersEntities.UserCondition;
import com.example.board.users.UsersEntities.UserDetailListResults;
import com.example.board.users.UsersEntities.UserSearchCondition;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UsersDBManager {
    private final UsersMapper usersMapper;
    public void updateUserProfile(String id, String nickname, String bio){
        UsersEntities.User user = UsersEntities.User.builder()
            .id(Integer.parseInt(id))
            .nickname(nickname)
            .bio(bio)
        .build();
        usersMapper.updateUserProfile(user);
    }

    public User getUserBaseProfile(UserCondition condition){
        return usersMapper.getUserBaseProfile(condition);
    }

    @Transactional(readOnly = true)
    public UserDetailListResults getUsers(UserSearchCondition condition) {
        int count = usersMapper.getUsersCountByCondition(condition);
        List<User> results = usersMapper.getUsersBySearchCondition(condition);
        return UserDetailListResults.builder()
          .counts(count)
          .results(results)
        .build();
    }

    public void updateUserProfileImage(String id, String path){
         UsersEntities.User user = UsersEntities.User.builder()
            .id(Integer.parseInt(id))
            .url(path)
        .build();
        usersMapper.updateUserProfileImage(user);
    }
}