package com.example.pfemanager.service;

public class DuplicateUserException extends IllegalArgumentException {

    private final String field;

    public DuplicateUserException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
