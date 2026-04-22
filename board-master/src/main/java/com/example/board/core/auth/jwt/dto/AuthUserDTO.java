package com.example.board.core.auth.jwt.dto;

import io.swagger.v3.oas.annotations.Parameter;

public record AuthUserDTO(
    @Parameter(hidden = true) String accountId,
    @Parameter(hidden = true) String role,
    @Parameter(hidden = true) String sessionId
) {
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
