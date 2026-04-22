package com.example.board.users;
import java.util.*;
import org.springframework.stereotype.Service;

import com.example.board.common.exceptions.NotFoundException;
import com.example.board.external_service.storage.Storage;
import com.example.board.users.UsersDTO.BaseUserListResponse;
import com.example.board.users.UsersDTO.BaseUserProfileResponse;
import com.example.board.users.UsersEntities.User;
import com.example.board.users.UsersEntities.UserDetailListResults;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsersService {
    private final UsersDBManager usersDBManager;
    private final Storage storage;

    public void userProfileUpdate(String id, String nickname, String bio){
        usersDBManager.updateUserProfile(id, nickname, bio);
    }
    public BaseUserProfileResponse userProfileGetById(String userId){
        UsersEntities.UserCondition condition = UsersEntities.UserCondition.builder()
            .id(Integer.parseInt(userId))
        .build();
        User user = usersDBManager.getUserBaseProfile(condition);
        if(user == null)
            throw new NotFoundException("userId", "유저를 찾을 수 없습니다.");
        String profileUrl = storage.getResourceUrl(user.getUrl());
        return BaseUserProfileResponse.from(user, profileUrl);
    }

    public BaseUserProfileResponse userProfileGetByUsername(String username){
        UsersEntities.UserCondition condition = UsersEntities.UserCondition.builder()
            .username(username)
        .build();
        User user = usersDBManager.getUserBaseProfile(condition);
        if(user == null)
            throw new NotFoundException("username", "유저를 찾을 수 없습니다.");
        String profileUrl = storage.getResourceUrl(user.getUrl());
        return BaseUserProfileResponse.from(user, profileUrl);
    }

    public BaseUserListResponse getUsersByUsername(String keyword) {
        if(keyword.length() < 3) {
            List<BaseUserProfileResponse> results = new ArrayList<>();
            return new BaseUserListResponse(0, results);
        }
        keyword = keyword.replace("$", "$$")
            .replace("%", "$%")
        .replace("_", "$_");
        UsersEntities.UserSearchCondition condition = UsersEntities.UserSearchCondition.builder()
            .username(keyword)
        .build();
        UserDetailListResults dbResult = usersDBManager.getUsers(condition);
        int count = dbResult.getCounts();
        List<User> dbUsers = dbResult.getResults();
        List<BaseUserProfileResponse> results = dbUsers.stream()
            .map(item -> {
                String profileUrl = storage.getResourceUrl(item.getUrl());
                return BaseUserProfileResponse.from(item, profileUrl);
            })
        .toList();
        return new BaseUserListResponse(count, results);
    }

    public BaseUserListResponse getUsersByNickname(String keyword) {
        if(keyword.length() < 3) {
            List<BaseUserProfileResponse> results = new ArrayList<>();
            return new BaseUserListResponse(0, results);
        }
        keyword = keyword.replace("$", "$$")
            .replace("%", "$%")
        .replace("_", "$_");
        UsersEntities.UserSearchCondition condition = UsersEntities.UserSearchCondition.builder()
            .nickname(keyword)
        .build();
        UserDetailListResults dbResult = usersDBManager.getUsers(condition);
        int count = dbResult.getCounts();
        List<User> dbUsers = dbResult.getResults();
        List<BaseUserProfileResponse> results = dbUsers.stream()
            .map(item -> {
                String profileUrl = storage.getResourceUrl(item.getUrl());
                return BaseUserProfileResponse.from(item, profileUrl);
            })
        .toList();
        return new BaseUserListResponse(count, results);
    }

    public void userProfileImageUpdate(String id, String path){
        usersDBManager.updateUserProfileImage(id, path);
    }
}
