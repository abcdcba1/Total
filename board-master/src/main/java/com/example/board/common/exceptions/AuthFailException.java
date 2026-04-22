package com.example.board.common.exceptions;

public class AuthFailException extends BaseException {
    private final String field;
    private final String code;
    public AuthFailException(String field, String code, String message) {
        super(message);
        this.code = code;
        this.field = field;
    }
    public String getField(){
        return this.field;
    }
    public String getCode(){
        return this.code;
    }
}
