package com.example.board.tokens;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.board.core.auth.jwt.annotations.Auth;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;
import com.example.board.tokens.TokensDTO.TokenPair;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tokens")
@RequiredArgsConstructor
public class TokensController {
    private final TokensService tokensService;

    @PostMapping("/login")
    @TokensResponses.loginSuccessResponseSpec
    public ResponseEntity<TokenPair> login(@Valid @RequestBody TokensDTO.LoginRequest request){
        TokenPair response = tokensService.login(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    @TokensResponses.tokenRefreshSpec
    public ResponseEntity<TokenPair> refresh(@RequestBody TokensDTO.TokenPair request){
        String accessToken = request.accessToken();
        String refreshTOken = request.refreshToken();
        TokenPair response = tokensService.refresh(accessToken, refreshTOken);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @Auth(required=true)
    @PostMapping("/logout")
    @TokensResponses.logoutResponseSpec
    public ResponseEntity<Void> logout(
        AuthUserDTO authUser,
        @Valid @RequestBody TokensDTO.LogoutRequest request
    ){
        String sessionId = request.sessionId();
        tokensService.logout(authUser.accountId(), sessionId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
