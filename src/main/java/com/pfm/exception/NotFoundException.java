package com.pfm.exception;

/** The record does not exist, or belongs to another user. */
public class NotFoundException extends AppException {
    public NotFoundException(String what) {
        super(what + " not found");
    }
}
