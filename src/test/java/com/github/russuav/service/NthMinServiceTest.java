package com.github.russuav.service;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.FileOutputStream;
import java.util.Arrays;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class NthMinServiceTest {

    @Autowired
    private NthMinService nthMinService;

    @TempDir
    Path tempDir;


    @Test
    void shouldFindNthMinWithNormalNumbers() {
        List<Integer> numbers = Arrays.asList(5, 2, 8, 1, 9, 3);
        int result = nthMinService.findNthMinWithHeap(numbers, 3);
        assertEquals(3, result); // отсортировано: [1,2,3,5,8,9]
    }

    @Test
    void shouldFindFirstMin() {
        List<Integer> numbers = Arrays.asList(10, 5, 8, 3, 7);
        int result = nthMinService.findNthMinWithHeap(numbers, 1);
        assertEquals(3, result); // самое минимальное
    }

    @Test
    void shouldHandleDuplicates() {
        List<Integer> numbers = Arrays.asList(5, 5, 3, 8, 1);
        int result = nthMinService.findNthMinWithHeap(numbers, 3);
        assertEquals(5, result); // [1,3,5,5,8]
    }

    @Test
    void shouldThrowExceptionWhenNTooLarge() throws Exception {
        // Создаем временный Excel файл с 3 числами
        String testFilePath = createTestExcelFile(Arrays.asList(1, 2, 3));

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            nthMinService.findNthMin(testFilePath, 5); // n=5 при всего 3 числах
        });

        assertTrue(exception.getMessage().contains("n должен быть от 1 до 3"));
    }

    @Test
    void shouldThrowExceptionWhenNZero() throws Exception {
        String testFilePath = createTestExcelFile(Arrays.asList(1, 2, 3));

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            nthMinService.findNthMin(testFilePath, 0); // n=0 - невалидный
        });

        assertTrue(exception.getMessage().contains("n должен быть от 1 до 3"));
    }

    @Test
    void shouldThrowExceptionWhenFileEmpty() throws Exception {
        String testFilePath = createTestExcelFile(Arrays.asList()); // пустой файл

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            nthMinService.findNthMin(testFilePath, 1);
        });

        assertTrue(exception.getMessage().contains("не содержит подходящих чисел"));
    }

    private String createTestExcelFile(List<Integer> numbers) throws Exception {
        String filePath = tempDir.resolve("test_numbers.xlsx").toString();

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             FileOutputStream fileOut = new FileOutputStream(filePath)) {

            var sheet = workbook.createSheet("Numbers");

            for (int i = 0; i < numbers.size(); i++) {
                var row = sheet.createRow(i);
                row.createCell(0).setCellValue(numbers.get(i));
            }

            workbook.write(fileOut);
        }

        return filePath;
    }
}