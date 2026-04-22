package com.example.board.common.exceptions;

public class DuplicateResourceException extends BaseException {
    private final String field;
    public DuplicateResourceException(String field, String message) {
        super(message);
        this.field = field;
    }
    public String getField(){
        return this.field;
    }
}
