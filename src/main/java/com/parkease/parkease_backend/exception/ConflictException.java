package com.parkease.parkease_backend.exception;

//HTTP 409
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
