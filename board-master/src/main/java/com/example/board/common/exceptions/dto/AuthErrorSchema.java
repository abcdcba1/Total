package com.example.board.common.exceptions.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthErrorSchema(
    String fieldName,
    @Schema(description = "어떤 에러가 나타났는지에 대한 코드", example = "AUTH_NOT_MATCH")
    String code,
    String message
){}