package com.example.board.accounts;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.board.common.exceptions.AuthFailException;
import com.example.board.common.exceptions.DuplicateResourceException;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;

@Service
@RequiredArgsConstructor
public class AccountsService {
    private final AccountsDBManager accountsDBManager;
    private final PasswordEncoder passwordEncoder;

    public void join(AccountsDTO.JoinRequest request) {
        String encodedPassword = passwordEncoder.encode(request.password());
        try {
            accountsDBManager.joinMember(request, encodedPassword);
        } catch (DuplicateKeyException e) {
            throw new DuplicateResourceException("userName", request.username() + " already exist.");
        }
    }

    public boolean checkUsername(AccountsDTO.UsernameCheckRequest request) {
        int resultNum = accountsDBManager.checkUsername(request.username());
        return (resultNum > 0);
    }

    public void changePassword(String accountId, AccountsDTO.PasswordChangeRequest request){
        String oldEncPassword = accountsDBManager.getEncPasswordById(accountId);
        if(oldEncPassword == null)
            throw new AuthFailException("", "AUTH_NOT_MATCH", "인증 정보가 올바르지 않습니다.");
        if(!passwordEncoder.matches(request.oldPassword(), oldEncPassword))
            throw new AuthFailException("oldPassword", "AUTH_NOT_MATCH", "인증 정보가 올바르지 않습니다.");
        String newEncPassword = passwordEncoder.encode(request.newPassword());
        accountsDBManager.updatePasswordById(accountId, newEncPassword);
    }

    public void deleteMember(String accountId, String password){
        String oldEncPassword = accountsDBManager.getEncPasswordById(accountId);
        if(oldEncPassword == null)
            throw new AuthFailException("", "AUTH_NOT_MATCH", "인증 정보가 올바르지 않습니다.");
        if(!passwordEncoder.matches(password, oldEncPassword))
            throw new AuthFailException("oldPassword", "AUTH_NOT_MATCH", "인증 정보가 올바르지 않습니다.");
        accountsDBManager.deleteMemberById(accountId);
    }
}