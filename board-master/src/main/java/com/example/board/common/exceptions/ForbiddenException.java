package com.example.board.common.exceptions;

public class ForbiddenException extends BaseException {
    private final String field;
    public ForbiddenException(String field, String message) {
        super(message);
        this.field = field;
    }
    public String getField(){
        return this.field;
    }
}
