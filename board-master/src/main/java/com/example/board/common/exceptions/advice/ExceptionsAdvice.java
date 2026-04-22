package com.example.board.common.exceptions.advice;

import java.util.*;

import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.example.board.common.exceptions.*;
import com.example.board.common.exceptions.dto.*;
import io.sentry.Sentry;

@ControllerAdvice
public class ExceptionsAdvice {
    // RequestBody 에서 @valid 를 통과하지 못하는 경우
    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<BadRequestErrorSchema> badRequestBodyHandler(MethodArgumentNotValidException e){
        List <BaseErrorSchema> errors = new ArrayList<>();
        for(FieldError error : e.getBindingResult().getFieldErrors())
            errors.add(new BaseErrorSchema(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            new BadRequestErrorSchema(errors)
        );
    }

    // 기타 예외 ex. BadRequestException가 걸리는 경우.
    @ExceptionHandler({
        BadRequestException.class,
        BadRequestException.class,
        BadRequestException.class,
        BadRequestException.class
    })
    public ResponseEntity<BadRequestErrorSchema> invalidImageHandler(BadRequestException e){
        List <BaseErrorSchema> errors = new ArrayList<>();
        errors.add(new BaseErrorSchema(e.getField(), e.getMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            new BadRequestErrorSchema(errors)
        );
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<BadRequestErrorSchema> handleMissingParams(MissingServletRequestPartException e) {
        String name = e.getRequestPartName();
        List <BaseErrorSchema> errors = new ArrayList<>();
        errors.add(new BaseErrorSchema(name, "필수 필드가 누락되었습니다."));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            new BadRequestErrorSchema(errors)
        );
    }

    // 401
    @ExceptionHandler(AuthFailException.class)
    public ResponseEntity<AuthErrorSchema> unauthorized(AuthFailException e){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
            new AuthErrorSchema(e.getField(), e.getCode(), e.getMessage())
        );
    }

    // 403
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<BaseErrorSchema> forbidden(ForbiddenException e){
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
            new BaseErrorSchema(e.getField(), e.getMessage())
        );
    }
    
    // 404
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<BaseErrorSchema> notFoundPage(Exception e){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            new BaseErrorSchema("page", "page not found")
        );
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<BaseErrorSchema> notFoundResource(NotFoundException e){
        String message = e.getMessage() == null? "resource not found": e.getMessage();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            new BaseErrorSchema(e.getField(), message)
        );
    }

    // 409
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<BaseErrorSchema> duplicate(DuplicateResourceException e){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            new BaseErrorSchema(e.getField(), e.getMessage())
        );
    }

    // 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseErrorSchema> serverError(Exception e){
        try {
            if (Sentry.isEnabled()) {
                Sentry.captureException(e);
            }
        } catch (Exception sentryEx) {
            
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            new BaseErrorSchema("", "server error")
        );
    }
}
