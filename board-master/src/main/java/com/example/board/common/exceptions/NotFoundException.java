package com.example.board.common.exceptions;

public class NotFoundException extends BaseException {
    private final String field;
    public NotFoundException(String field, String message) {
        super(message);
        this.field = field;
    }
    public String getField(){
        return this.field;
    }
}
