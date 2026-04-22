package com.example.board.tokens;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.board.tokens.TokensDTO.IssuedTokenContext;
import com.example.board.tokens.TokensEntities.Session;
import com.example.board.users.UsersMapper;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TokensDBManager {
    private final UsersMapper usersMapper;
    private final TokensMapper tokensMapper;

    // 로그인 성공 이후부터 처리.
    @Transactional
    protected void afterLoginSuccess(IssuedTokenContext issuedTokenContext) {
        usersMapper.touchUser(issuedTokenContext.accountId());
        // 이후 session table에 access, refresh, uuid add.
        tokensMapper.createSession(issuedTokenContext.toEntity());
    }

    @Transactional
    protected boolean refresh(IssuedTokenContext oldToken, IssuedTokenContext newToken){
        String sessionId = oldToken.sessionId();
        Session session = tokensMapper.getSessionById(sessionId);

        // 1. 실제 session이 없는 경우 아무것도 하지 않는다.
        if(session == null) return false;
        
        // 2. DB에 저장되어 있는 session 정보와 요청이 들어온 Session 정보와 비교해서 아래의 경우 expire 된 것 재사용 한 것.
        // (1) db에 저장된 refresh != oldToken의 refresh
        // (2) db에 저장된 access != oldToken의 access
        String oldAccess = oldToken.accessToken();
        String oldRefresh = oldToken.refreshToken();
        if((!session.getAccessToken().equals(oldAccess)) || (!session.getRefreshToken().equals(oldRefresh)))
        {
            tokensMapper.removeSessionById(sessionId);
            return false;
        }

        // 3. 여기까지 오면 토큰은 다 맞음. 그런데 db에 저장된 accountId != oldToken의 accountId인 경우 도용.
        // accountId 기반으로 다 날릴지 고민해 볼 것.
        if(session.getAccountId() != oldToken.accountId())
        {
            tokensMapper.removeSessionById(sessionId);
            return false;
        }
        int res = tokensMapper.updateSessionById(newToken.toEntity());
        return (res > 0);
    }

    protected int logout(IssuedTokenContext issuedTokenContext) {
        return tokensMapper.removeSession(issuedTokenContext.toEntity());
    }
}
