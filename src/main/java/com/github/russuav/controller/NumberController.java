package com.github.russuav.controller;

import com.github.russuav.dto.ErrorResponse;
import com.github.russuav.dto.NthMinResponse;
import com.github.russuav.service.NthMinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/numbers")
public class NumberController {

    @Autowired
    private NthMinService nthMinService;

    @Operation(
            summary = "Найти N-ное минимальное число из Excel файла",
            description = "Читает числа из первого столбца первого листа XLSX файла " +
                    "и возвращает N-ное минимальное число"
    )
    @PostMapping("/nth-min")
    public ResponseEntity<?> findNthMin(
            @Parameter(description = "Путь к .xlsx файлу", example = "C:/data/numbers.xlsx")
            @RequestParam String filePath,

            @Parameter(description = "Порядковый номер минимального элемента (отсчет с 1)", example = "3")
            @RequestParam int n) {

        long startTime = System.currentTimeMillis();

        try {
            int result = nthMinService.findNthMin(filePath, n);
            long processingTime = System.currentTimeMillis() - startTime;

            NthMinResponse response = new NthMinResponse(
                    result, filePath, n, "max-heap", processingTime
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ErrorResponse errorResponse = new ErrorResponse(
                    "Ошибка", e.getMessage(), System.currentTimeMillis()
            );

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}