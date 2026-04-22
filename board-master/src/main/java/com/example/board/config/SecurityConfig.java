package com.example.board.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.*;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final String[] swaggerPattern = {"/swagger-ui/**", "/v3/api-docs/**", "/redoc.html"};
    private final HostHeaderFilter hostHeaderFilter;

    // 생성자 주입 (prod가 아닐 때는 필터 빈이 생성되지 않으므로 required=false 처리)
    public SecurityConfig(@Autowired(required = false) HostHeaderFilter hostHeaderFilter) {
        this.hostHeaderFilter = hostHeaderFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    @Bean
    @Profile("!prod")
    WebSecurityCustomizer webSecurityCustomizer() {
        // swagger security 제외.
        return web -> web.ignoring().requestMatchers(swaggerPattern);
    }

    @Bean
    @Profile("!prod")
    SecurityFilterChain localFilterChain(HttpSecurity http){
        http.httpBasic(basic -> basic.disable())
        .cors(cors -> cors.configurationSource(devCorsConfigurationSource()))
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session ->  session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            auth -> auth
            .requestMatchers(swaggerPattern).permitAll()
            .anyRequest().permitAll()
        );
        return http.build();
    }

    @Bean
    @Profile("prod")
    SecurityFilterChain prodFilterChain(HttpSecurity http){
        //
        http.httpBasic(basic -> basic.disable())
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session ->  session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            auth -> auth
            .requestMatchers(swaggerPattern).denyAll()
            .anyRequest().permitAll()
        );
        // filter 추가 O
        if (hostHeaderFilter != null) {
            http.addFilterBefore(hostHeaderFilter, UsernamePasswordAuthenticationFilter.class);
        }
        return http.build();
    }

    @Bean
    @Profile("prod")
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();        
        config.setAllowedOrigins(List.of(
            "http://localhost:5173",
            "https://board-dawn-rain-1810.fly.dev",
            "https://api.board-demo-project.co.kr",
            "https://board-demo-project.co.kr"
        ));
        
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Cache-Control"));
        config.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    // 2. 그 외 모든 환경(local, test 등)을 위한 CORS 설정
    @Bean
    @Profile("!prod")
    public CorsConfigurationSource devCorsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("*"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
