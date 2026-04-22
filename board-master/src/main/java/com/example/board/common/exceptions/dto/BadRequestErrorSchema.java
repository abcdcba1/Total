package com.example.board.common.exceptions.dto;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.*;

public record BadRequestErrorSchema(
    @ArraySchema(schema = @Schema(implementation = BaseErrorSchema.class, description = "여러 필드에 에러가 나온 경우, 해당 목록들"))
    List<BaseErrorSchema> errors
){}
