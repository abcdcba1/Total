package com.example.board.accounts;
import org.apache.ibatis.annotations.Mapper;

import com.example.board.accounts.AccountsEntities.Account;
import com.example.board.accounts.AccountsEntities.User;
import com.example.board.accounts.AccountsEntities.BasicLogin;

@Mapper
public interface AccountsMapper {
    int createAccount(Account account);
    void createUser(User user);
    int checkUsername(String username);
    BasicLogin getEncPasswordByUsername(String username);
    String getEncPasswordById(int id);
    void changePassword(Account account);
    void deleteMemberById(int id);
}
