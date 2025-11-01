package com.github.russuav.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NthMinResponse {
    private int result;
    private String filePath;
    private int n;
    private String algorithm;
    private long processingTimeMs;
}