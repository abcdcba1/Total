package com.example.board.core.auth.jwt;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.example.board.common.exceptions.AuthFailException;
import com.example.board.core.auth.jwt.annotations.Auth;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.method.HandlerMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor{
    private final JwtProvider jwtProvider;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        Auth authAnnotation = handlerMethod.getMethodAnnotation(Auth.class);
        if (authAnnotation == null) {
            return true;
        }
        String token = extractToken(request);
        if (StringUtils.hasText(token)) {
            try {
                Claims claims = jwtProvider.validateAccessToken(token, true);
                request.setAttribute("accountId", claims.get("accountId", String.class));
                request.setAttribute("role", claims.get("role", String.class));
                request.setAttribute("sessionId", claims.get("sessionId", String.class));
                return (claims != null);
            } catch (Exception e) {
                throw new AuthFailException("accessToken", "AUTH_NOT_MATCH", "토큰이 올바르지 않습니다.");
            }
        } else if (authAnnotation.required()) {
            throw new AuthFailException("accessToken", "AUTH_NOT_MATCH", "토큰이 올바르지 않습니다.");
        }
        return true;
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
