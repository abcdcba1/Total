package com.example.board.tokens;

import org.apache.ibatis.annotations.Mapper;
import com.example.board.tokens.TokensEntities.Session;

@Mapper
public interface TokensMapper {
    void createSession(Session session);
    Session getSessionById(String id);
    int updateSessionById(Session session);
    int removeSession(Session session);
    void removeSessionById(String session);
}
