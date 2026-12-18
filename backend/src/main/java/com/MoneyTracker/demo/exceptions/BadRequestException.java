package com.MoneyTracker.demo.exceptions;

/** The request is understood but a value is not acceptable (HTTP 400). */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
