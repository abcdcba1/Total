package com.example.board.common.exceptions.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "2xx 이외의 응답인 경우, 기본 에러 응답 스펙")
public record BaseErrorSchema(
    String fieldName,
    String message
){}

