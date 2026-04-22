package com.example.board.check;
import org.springframework.web.bind.annotation.*;
import com.example.board.core.auth.jwt.annotations.Auth;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;

@RestController
@RequestMapping("/check")
public class CheckController {
    @GetMapping("/health")
    public String getHealth(){
        return "Hello World";
    }

    @Auth(required=true)
    @GetMapping("/auth")
    public String getAuth(AuthUserDTO authUser){
        return "Hello " + authUser.accountId();
    }
}
