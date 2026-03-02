package com.raven.calculator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.raven.calculator.enums.OperationType;
import com.raven.calculator.model.CalculationRequest;
import com.raven.calculator.model.CalculationResponse;
import com.raven.calculator.service.CalculatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CalculatorControllerTest {

    @Mock
    private CalculatorService calculatorService;

    @InjectMocks
    private CalculatorController calculatorController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(calculatorController).build();
    }

    @Test
    void calculate_shouldReturn201WithCalculationResponse() throws Exception {
        CalculationRequest request = new CalculationRequest();
        request.setOperation(OperationType.ADD);
        request.setOperandA(new BigDecimal("10"));
        request.setOperandB(new BigDecimal("5"));

        CalculationResponse response = new CalculationResponse();
        response.setOperandA(new BigDecimal("10"));
        response.setOperandB(new BigDecimal("5"));
        response.setResult(new BigDecimal("15"));
        response.setTimestamp(LocalDateTime.now());

        when(calculatorService.calculate(any(CalculationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.result").value(15));
    }

    @Test
    void calculate_shouldDelegateToService() throws Exception {
        CalculationRequest request = new CalculationRequest();
        request.setOperation(OperationType.MULTIPLY);
        request.setOperandA(new BigDecimal("3"));
        request.setOperandB(new BigDecimal("4"));

        CalculationResponse response = new CalculationResponse();
        response.setResult(new BigDecimal("12"));
        response.setTimestamp(LocalDateTime.now());

        when(calculatorService.calculate(any(CalculationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(calculatorService, times(1)).calculate(any(CalculationRequest.class));
    }

    @Test
    void calculate_whenServiceThrowsArithmeticException_shouldPropagateAsServletException() throws Exception {
        CalculationRequest request = new CalculationRequest();
        request.setOperation(OperationType.DIVIDE);
        request.setOperandA(new BigDecimal("10"));
        request.setOperandB(new BigDecimal("0"));

        when(calculatorService.calculate(any(CalculationRequest.class)))
                .thenThrow(new ArithmeticException("No se puede dividir por cero"));

        assertThrows(Exception.class, () ->
                mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))));
    }

    @Test
    void calculate_responseBodyShouldContainOperandAndResult() throws Exception {
        CalculationRequest request = new CalculationRequest();
        request.setOperation(OperationType.SUBTRACT);
        request.setOperandA(new BigDecimal("20"));
        request.setOperandB(new BigDecimal("8"));

        CalculationResponse response = new CalculationResponse();
        response.setOperandA(new BigDecimal("20"));
        response.setOperandB(new BigDecimal("8"));
        response.setResult(new BigDecimal("12"));
        response.setTimestamp(LocalDateTime.now());

        when(calculatorService.calculate(any())).thenReturn(response);

        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(jsonPath("$.operandA").value(20))
                .andExpect(jsonPath("$.operandB").value(8))
                .andExpect(jsonPath("$.result").value(12));
    }
}
