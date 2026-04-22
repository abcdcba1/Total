package com.example.board.common.annotations;
import java.lang.annotation.*;
import org.springframework.core.annotation.AliasFor;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import org.springframework.http.MediaType;


@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Parameter(content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE))
public @interface ImageParam {
    @AliasFor(annotation = Parameter.class, attribute = "description")
    String description() default "이미지 파일";
}