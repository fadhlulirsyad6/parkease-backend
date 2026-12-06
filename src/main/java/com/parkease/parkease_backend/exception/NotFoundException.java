package com.parkease.parkease_backend.exception;

//HTTP 404
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
