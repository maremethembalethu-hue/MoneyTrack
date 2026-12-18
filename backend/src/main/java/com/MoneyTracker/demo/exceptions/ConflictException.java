package com.MoneyTracker.demo.exceptions;

/** Duplicate name, or the record is still in use (HTTP 409). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
