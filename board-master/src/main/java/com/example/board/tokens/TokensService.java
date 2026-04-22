package com.example.board.tokens;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.board.accounts.AccountsEntities.BasicLogin;
import com.example.board.common.exceptions.AuthFailException;
import com.example.board.common.exceptions.ForbiddenException;
import com.example.board.accounts.AccountsDBManager;
import com.example.board.core.auth.jwt.JwtProvider;
import com.example.board.core.auth.jwt.dto.TokenDTO;
import com.example.board.tokens.TokensDTO.*;

import io.jsonwebtoken.Claims;

import java.time.Instant;
import java.util.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TokensService {
    private final AccountsDBManager accountsDBManager;
    private final TokensDBManager tokensDBManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public TokenPair login(TokensDTO.LoginRequest request) {
        BasicLogin accountInfo = accountsDBManager.getEncPasswordByUsername(request.username());
        if(accountInfo == null)
            throw new AuthFailException("", "AUTH_NOT_MATCH", "인증 정보가 올바르지 않습니다.");
        if(!passwordEncoder.matches(request.password(), accountInfo.getPassword()))
            throw new AuthFailException("", "AUTH_NOT_MATCH", "인증 정보가 올바르지 않습니다.");
        int accountId = accountInfo.getId();
        String sessionId = UUID.randomUUID().toString();
        Map<String, String> accessInfo = new TokenDTO.AccessTokenInfo(accountId + "", "USER", sessionId).toClaims();
        Map<String, String> refreshInfo = new TokenDTO.RefreshTokenInfo(sessionId).toClaims();

        Instant now = Instant.now();
        String accessToken = jwtProvider.generateJwtToken(now, accessInfo);
        String refreshToken = jwtProvider.generateJwtToken(now, refreshInfo);

        // sessionId, accessToken, refreshToken 넘겨서 session Table에 추가. (sessionInfo 같이.)
        IssuedTokenContext issuedTokenContext = new IssuedTokenContext(sessionId, accountId, accessToken, refreshToken);
        tokensDBManager.afterLoginSuccess(issuedTokenContext);
        return new TokenPair(accessToken, refreshToken);
    }

    public TokenPair refresh(String accessToken, String refreshToken){
        // TODO: access, refresh spec이 바뀌어도 유동적으로 대처할 수 있게.
        Claims accessClaims = jwtProvider.validateAccessToken(accessToken, false);
        
        String accessSessionId = (String)accessClaims.get("sessionId");
        String accessRole = (String)accessClaims.get("role");
        String accessAccountId = (String)accessClaims.get("accountId");
        String refreshSessionId = jwtProvider.validateRefreshToken(refreshToken);
        
        // 1. sessionId가 일치하지 않는 경우.
        if(!accessSessionId.equals(refreshSessionId))
            throw new AuthFailException("", "AUTH_NOT_MATCH", "인증 정보가 올바르지 않습니다.");
        Map<String, String> accessInfo = new TokenDTO.AccessTokenInfo(accessAccountId + "", accessRole, accessSessionId).toClaims();
        Map<String, String> refreshInfo = new TokenDTO.RefreshTokenInfo(refreshSessionId).toClaims();

        Instant now = Instant.now();
        String newAccessToken = jwtProvider.generateJwtToken(now, accessInfo);
        String newRefreshToken = jwtProvider.generateJwtToken(now, refreshInfo);
        int accountId = Integer.parseInt(accessAccountId);

        IssuedTokenContext oldTokenContext = new IssuedTokenContext(accessSessionId, accountId, accessToken, refreshToken);
        IssuedTokenContext newTokenContext = new IssuedTokenContext(accessSessionId, accountId, newAccessToken, newRefreshToken);
        
        // rotate 실패.
        if(!tokensDBManager.refresh(oldTokenContext, newTokenContext))
            throw new AuthFailException("session", "INVALID_SESSION", "유효하지 않은 세션입니다.");
        return new TokenPair(newAccessToken, newRefreshToken);
    }

    public void logout(String accountId, String sessionId){
        IssuedTokenContext issuedTokenContext 
        = new IssuedTokenContext(sessionId, Integer.parseInt(accountId));
        int deleted = tokensDBManager.logout(issuedTokenContext);
        if(deleted == 0)
            throw new ForbiddenException("sessionId", "session에 접근할 권한이 없습니다.");
    }
}
