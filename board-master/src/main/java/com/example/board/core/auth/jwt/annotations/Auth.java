package com.example.board.core.auth.jwt.annotations;
import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.PARAMETER}) // 메서드 레벨 또는 파라미터 레벨에서 사용
@Retention(RetentionPolicy.RUNTIME)
public @interface Auth {
    boolean required() default true;
}
