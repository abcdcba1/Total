package com.example.board.config;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.*;

@Component
@Profile("prod")
public class HostHeaderFilter extends OncePerRequestFilter {

    private final Set<String> allowedHosts = Set.of(
        "https://board-dawn-rain-1810.fly.dev",
        "https://api.board-demo-project.co.kr",
        "board-dawn-rain-1810.fly.dev",
        "api.board-demo-project.co.kr"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        if (request.getRequestURI().startsWith("/api")) {
            String host = Optional.ofNullable(request.getHeader("X-Forwarded-Host"))
                                  .orElse(request.getHeader("Host"));

            if (host != null && host.contains(":")) {
                host = host.split(":")[0];
            }

            if (host == null || !allowedHosts.contains(host)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Host Header");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
