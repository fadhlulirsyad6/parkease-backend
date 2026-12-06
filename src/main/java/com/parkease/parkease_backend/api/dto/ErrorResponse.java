package com.parkease.parkease_backend.api.dto;

import java.util.List;

public record ErrorResponse(int status, String error, String message, List<InvalidField> invalidFields) {

    public record InvalidField(String field, String reason) {
    }
}
