package com.example.board.accounts;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.board.accounts.AccountsDTO.UsernameCheckResponse;
import com.example.board.core.auth.jwt.annotations.Auth;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountsController {
    private final AccountsService accountService;

    @PostMapping("/join")
    @AccountsResponses.JoinResponseSpec
    public ResponseEntity<Void> join(@Valid @RequestBody AccountsDTO.JoinRequest request){
        accountService.join(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/username/check")
    @AccountsResponses.UsernameCheckResponseSpec
    public ResponseEntity<UsernameCheckResponse> usernameCheck(
        @Valid @RequestBody AccountsDTO.UsernameCheckRequest request
    ){
        boolean exists = accountService.checkUsername(request);
        UsernameCheckResponse response = new UsernameCheckResponse(exists);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Auth(required=true)
    @PutMapping("/password")
    @AccountsResponses.PasswordChangeResponseSpec
    public ResponseEntity<Void> passwordChange(
        AuthUserDTO authUser,
        @Valid @RequestBody AccountsDTO.PasswordChangeRequest request
    ){
        String accountId = authUser.accountId();
        accountService.changePassword(accountId, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Auth(required=true)
    @DeleteMapping("/me")
    @AccountsResponses.DeleteAccountResponseSpec
    public ResponseEntity<Void> deleteMember(
        AuthUserDTO authUser,
        @Valid @RequestBody AccountsDTO.AccountDeleteRequest request
    ){
        String accountId = authUser.accountId();
        accountService.deleteMember(accountId, request.password());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
