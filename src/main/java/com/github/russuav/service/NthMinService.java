package com.github.russuav.service;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

@Service
public class NthMinService {

    public int findNthMin(String filePath, int n) {
        if (!StringUtils.hasText(filePath)) {
            throw new IllegalArgumentException("Путь не может быть пустым.");
        }

        List<Integer> numbers = readNumbersFromExcel(filePath);

        if (numbers.isEmpty()) {
            throw new IllegalArgumentException("Файл не содержит подходящих чисел в первом столбце.");
        }

        if (n < 1 || n > numbers.size()) {
            throw new IllegalArgumentException("n должен быть от 1 до " + numbers.size());
        }

        return findNthMinWithHeap(numbers, n);
    }

    private List<Integer> readNumbersFromExcel(String filePath) {
        List<Integer> numbers = new ArrayList<>();

        try (FileInputStream file = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(file)) {

            Sheet sheet = workbook.getSheetAt(0); // Первый лист

            if (sheet == null) {
                throw new IllegalArgumentException("Первый лист не найден в файле");
            }

            for (Row row : sheet) {
                Cell cell = row.getCell(0, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (cell == null) continue;

                switch (cell.getCellType()) {
                    case NUMERIC:
                        double value = cell.getNumericCellValue();
                        if (value == Math.floor(value) && !Double.isInfinite(value)) {
                            numbers.add((int) value);
                        }
                        break;
                    case STRING:
                        String stringValue = cell.getStringCellValue().trim();
                        if (!stringValue.isEmpty()) {
                            try {
                                numbers.add(Integer.parseInt(stringValue));
                            } catch (NumberFormatException ignored) {
                                // если не число, то игнорируем
                            }
                        }
                        break;
                    default:
                        // пропускаем другие типы ячеек
                        break;
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения файла: " + e.getMessage(), e);
        }

        return numbers;
    }

    int findNthMinWithHeap(List<Integer> numbers, int n) {
        // Max-Heap — мы всегда можем получить максимальный элемент за O(1)
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());

        for (int number : numbers) {
            if (maxHeap.size() < n) {
                maxHeap.offer(number);
            } else if (number < maxHeap.peek()) {
                // если найдено число меньше текущего максимума среди наших кандидатов
                maxHeap.poll();    // убираем "большого" кандидата
                maxHeap.offer(number); // добавляем нового кандидата
            }
        }

        return maxHeap.peek();
    }
}