package com.pfm.exception;

/** The user sent input that breaks a business rule. The message is safe to show. */
public class ValidationException extends AppException {
    public ValidationException(String message) {
        super(message);
    }
}
