package com.github.russuav.controller;

import com.github.russuav.service.NthMinService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NumberController.class)
class NumberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NthMinService nthMinService;

    @Test
    void shouldReturnNthMinSuccess() throws Exception {
        when(nthMinService.findNthMin(anyString(), eq(3))).thenReturn(5);

        mockMvc.perform(post("/api/numbers/nth-min")
                        .param("filePath", "/any/path.xlsx")
                        .param("n", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(5))
                .andExpect(jsonPath("$.algorithm").value("max-heap"));
    }

    @Test
    void shouldReturnErrorForInvalidN() throws Exception {
        when(nthMinService.findNthMin(anyString(), eq(0)))
                .thenThrow(new IllegalArgumentException("n должен быть от 1 до 5"));

        mockMvc.perform(post("/api/numbers/nth-min")
                        .param("filePath", "/test/path.xlsx")
                        .param("n", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"))
                .andExpect(jsonPath("$.message").value("n должен быть от 1 до 5"));
    }

    @Test
    void shouldReturnErrorForFileNotFound() throws Exception {
        when(nthMinService.findNthMin(anyString(), eq(1)))
                .thenThrow(new RuntimeException("Файл не найден"));

        mockMvc.perform(post("/api/numbers/nth-min")
                        .param("filePath", "/nonexistent/file.xlsx")
                        .param("n", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"))
                .andExpect(jsonPath("$.message").exists());
    }
}