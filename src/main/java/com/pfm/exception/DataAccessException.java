package com.pfm.exception;

/** Wraps a checked SQLException. */
public class DataAccessException extends AppException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
