package com.example.board.common.annotations;
import java.lang.annotation.*;
import com.example.board.common.validators.SantizeValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SantizeValidator.class)
public @interface Santize {
    String message() default "허용되지 않는 스크립트가 포함되어 있거나 길이가 너무 깁니다.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    
    String mode() default Mode.STRICT;
    class Mode {
        private Mode(){}
        public static final String STRICT = "STRICT";
        public static final String HTML = "HTML";
    }
    int maxLength() default Integer.MAX_VALUE;
}
