package com.example.board.common.exceptions;

public class BadRequestException extends BaseException {
    private final String field;
    public BadRequestException(String field, String message) {
        super(message);
        this.field = field;
    }
    public String getField(){
        return this.field;
    }
}
