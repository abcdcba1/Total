package com.example.board.users;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import com.example.board.users.UsersEntities.User;
import com.example.board.users.UsersEntities.UserCondition;
import com.example.board.users.UsersEntities.UserSearchCondition;

@Mapper
public interface UsersMapper {
    void touchUser(Integer userId);
    void updateUserProfile(User user);
    void updateUserProfileImage(User user);
    User getUserBaseProfile(UserCondition condition);
    int getUsersCountByCondition(UserSearchCondition condition);
    List<User> getUsersBySearchCondition(UserSearchCondition condition);
}
