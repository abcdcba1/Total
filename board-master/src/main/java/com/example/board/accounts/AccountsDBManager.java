package com.example.board.accounts;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.board.accounts.AccountsEntities.BasicLogin;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AccountsDBManager {
    private final AccountsMapper accountsMapper;

    @Transactional
    protected void joinMember(AccountsDTO.JoinRequest request, String encodedPassword) {
        AccountsEntities.Account account = AccountsEntities.Account.builder()
            .username(request.username())
            .password(encodedPassword)
            .email(request.email())
        .build();
        accountsMapper.createAccount(account); // insert 후 pk(id) 획득

        AccountsEntities.User user = AccountsEntities.User.builder()
            .id(account.getId())
            .nickname(request.nickname())
            .build();
        accountsMapper.createUser(user);
    }

    protected int checkUsername(String username){
        return accountsMapper.checkUsername(username);
    }

    
    public BasicLogin getEncPasswordByUsername(String username){
        return accountsMapper.getEncPasswordByUsername(username);
    }

    public String getEncPasswordById(String id){
        return accountsMapper.getEncPasswordById(Integer.parseInt(id));
    }

    public void updatePasswordById(String id, String password){
        AccountsEntities.Account account = AccountsEntities.Account.builder()
            .id(Integer.parseInt(id))
            .password(password)
        .build();
        accountsMapper.changePassword(account);
    }

    public void deleteMemberById(String id){
        accountsMapper.deleteMemberById(Integer.parseInt(id));
    }
}
