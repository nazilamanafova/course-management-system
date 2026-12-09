package com.example.coursemanagementsystem.exception;

public class AccessFrozenException extends RuntimeException {
    public AccessFrozenException(String message) {
        super(message);
    }
}
