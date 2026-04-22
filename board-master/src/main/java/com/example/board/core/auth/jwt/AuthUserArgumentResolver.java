package com.example.board.core.auth.jwt;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class AuthUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(AuthUserDTO.class);
    }

    @Override
    public Object resolveArgument(
        MethodParameter parameter, 
        ModelAndViewContainer mavContainer,
        NativeWebRequest webRequest, 
        WebDataBinderFactory binderFactory
    ) {
        HttpServletRequest request = (HttpServletRequest) webRequest.getNativeRequest();
        String accountId = (String) request.getAttribute("accountId");
        String role = (String) request.getAttribute("role");
        String sessionId = (String) request.getAttribute("sessionId");
        // Auth 쪽에서 안 보내졌다면, Guest 유저이므로 Guest 처리.
        if (accountId == null) {
            return new AuthUserDTO("0", "GUEST", "0");
        }
        return new AuthUserDTO(accountId, role, sessionId);
    }
}
