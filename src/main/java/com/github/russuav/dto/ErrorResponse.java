package com.github.russuav.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponse {
    private final String status;
    private final String message;
    private final long timestamp;
}