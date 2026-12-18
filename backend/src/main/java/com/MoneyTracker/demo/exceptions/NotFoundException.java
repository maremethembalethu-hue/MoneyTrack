package com.MoneyTracker.demo.exceptions;

/** The requested category or transaction does not exist (HTTP 404). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
