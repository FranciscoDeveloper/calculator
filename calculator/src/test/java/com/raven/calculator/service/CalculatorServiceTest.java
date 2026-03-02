package com.raven.calculator.service;

import com.raven.calculator.entities.Operation;
import com.raven.calculator.enums.OperationType;
import com.raven.calculator.model.CalculationRequest;
import com.raven.calculator.model.CalculationResponse;
import com.raven.calculator.repository.CalculatorRepository;
import com.raven.calculator.repository.mapper.OperatorMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculatorServiceTest {

    @Mock
    private CalculatorRepository calculatorRepository;

    @Mock
    private OperatorMapper operatorMapper;

    @InjectMocks
    private CalculatorService calculatorService;

    private CalculationRequest buildRequest(OperationType type, String a, String b) {
        CalculationRequest req = new CalculationRequest();
        req.setOperation(type);
        req.setOperandA(new BigDecimal(a));
        req.setOperandB(new BigDecimal(b));
        return req;
    }

    private void stubMapper() {
        Operation dummyEntity = new Operation();
        when(operatorMapper.toOperator(any(CalculationResponse.class))).thenReturn(dummyEntity);
        when(calculatorRepository.save(any(Operation.class))).thenReturn(dummyEntity);
    }

    @Test
    void calculate_add_shouldReturnCorrectSum() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.ADD, "10", "5");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, new BigDecimal("15").compareTo(response.getResult()));
    }

    @Test
    void calculate_add_withNegativeNumbers_shouldReturnCorrectSum() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.ADD, "-3", "-7");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, new BigDecimal("-10").compareTo(response.getResult()));
    }

    @Test
    void calculate_subtract_shouldReturnCorrectDifference() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.SUBTRACT, "10", "3");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, new BigDecimal("7").compareTo(response.getResult()));
    }

    @Test
    void calculate_multiply_shouldReturnCorrectProduct() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.MULTIPLY, "6", "7");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, new BigDecimal("42").compareTo(response.getResult()));
    }

    @Test
    void calculate_multiply_byZero_shouldReturnZero() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.MULTIPLY, "9999", "0");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, BigDecimal.ZERO.compareTo(response.getResult()));
    }

    @Test
    void calculate_divide_shouldReturnCorrectQuotient() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.DIVIDE, "10", "4");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, new BigDecimal("2.5").compareTo(response.getResult()));
    }

    @Test
    void calculate_divide_byZero_shouldThrowArithmeticException() {
        CalculationRequest request = buildRequest(OperationType.DIVIDE, "10", "0");

        assertThrows(ArithmeticException.class, () -> calculatorService.calculate(request));
        verify(calculatorRepository, never()).save(any());
    }

    @Test
    void calculate_power_withIntegerExponent_shouldReturnCorrectResult() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.POWER, "2", "10");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, new BigDecimal("1024").compareTo(response.getResult()));
    }

    @Test
    void calculate_average_shouldReturnMeanOfTwoNumbers() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.AVERAGE, "10", "20");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, new BigDecimal("15").compareTo(response.getResult()));
    }

    @Test
    void calculate_percentage_shouldReturnCorrectPercentage() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.PERCENTAGE, "200", "50");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, new BigDecimal("100").compareTo(response.getResult()));
    }

    @Test
    void calculate_modulus_enumNameMismatchWithSwitchCase_shouldThrowIllegalArgumentException() {
        CalculationRequest request = buildRequest(OperationType.MODULUS, "10", "3");

        assertThrows(IllegalArgumentException.class, () -> calculatorService.calculate(request));
        verify(calculatorRepository, never()).save(any());
    }

    @Test
    void calculate_modulus_withZeroDivisor_alsoThrowsIllegalArgumentExceptionDueToEnumMismatch() {
        CalculationRequest request = buildRequest(OperationType.MODULUS, "10", "0");

        assertThrows(IllegalArgumentException.class, () -> calculatorService.calculate(request));
    }

    @Test
    void calculate_absoluteValue_enumNameMismatchWithSwitchCase_shouldThrowIllegalArgumentException() {
        CalculationRequest request = buildRequest(OperationType.ABSOLUTE_VALUE, "-5", "0");

        assertThrows(IllegalArgumentException.class, () -> calculatorService.calculate(request));
        verify(calculatorRepository, never()).save(any());
    }

    @Test
    void calculate_squareRoot_enumNotImplementedInSwitch_shouldThrowIllegalArgumentException() {
        CalculationRequest request = buildRequest(OperationType.SQUARE_ROOT, "9", "0");

        assertThrows(IllegalArgumentException.class, () -> calculatorService.calculate(request));
    }

    @Test
    void calculate_shouldPersistOperationToRepository() {
        Operation savedEntity = new Operation();
        when(operatorMapper.toOperator(any(CalculationResponse.class))).thenReturn(savedEntity);
        when(calculatorRepository.save(any(Operation.class))).thenReturn(savedEntity);

        calculatorService.calculate(buildRequest(OperationType.ADD, "1", "1"));

        verify(calculatorRepository, times(1)).save(any(Operation.class));
    }

    @Test
    void calculate_shouldSetUserIdToZero() {
        Operation capturedEntity = new Operation();
        when(operatorMapper.toOperator(any(CalculationResponse.class))).thenReturn(capturedEntity);

        calculatorService.calculate(buildRequest(OperationType.ADD, "1", "1"));

        assertEquals(0L, capturedEntity.getUserId());
    }

    @Test
    void calculate_shouldReturnResponseWithCorrectOperands() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.ADD, "3", "4");

        CalculationResponse response = calculatorService.calculate(request);

        assertEquals(0, new BigDecimal("3").compareTo(response.getOperandA()));
        assertEquals(0, new BigDecimal("4").compareTo(response.getOperandB()));
    }

    @Test
    void calculate_shouldReturnResponseWithNonNullTimestamp() {
        stubMapper();
        CalculationRequest request = buildRequest(OperationType.MULTIPLY, "2", "3");

        CalculationResponse response = calculatorService.calculate(request);

        assertNotNull(response.getTimestamp());
    }
}
