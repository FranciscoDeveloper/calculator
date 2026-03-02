package com.raven.calculator.service;

import com.raven.calculator.entities.Operation;
import com.raven.calculator.enums.OperationType;
import com.raven.calculator.repository.CalculatorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {

    @Mock
    private CalculatorRepository calculatorRepository;

    @InjectMocks
    private HistoryService historyService;

    private final Pageable pageable = PageRequest.of(0, 10, Sort.by("timestamp").descending());

    @Test
    void getHistory_withNoFilters_shouldCallFindAll() {
        Page<Operation> expectedPage = new PageImpl<>(List.of());
        when(calculatorRepository.findAll(pageable)).thenReturn(expectedPage);

        Page<Operation> result = historyService.getHistory(null, null, null, pageable);

        assertEquals(expectedPage, result);
        verify(calculatorRepository, times(1)).findAll(pageable);
        verify(calculatorRepository, never()).findByOperation(any(), any());
        verify(calculatorRepository, never()).findByTimestampBetween(any(), any(), any());
        verify(calculatorRepository, never()).findByOperationAndTimestampBetween(any(), any(), any(), any());
    }

    @Test
    void getHistory_withOnlyOperationType_shouldCallFindByOperation() {
        Page<Operation> expectedPage = new PageImpl<>(List.of(new Operation()));
        when(calculatorRepository.findByOperation(OperationType.ADD, pageable)).thenReturn(expectedPage);

        Page<Operation> result = historyService.getHistory(OperationType.ADD, null, null, pageable);

        assertEquals(expectedPage, result);
        verify(calculatorRepository, times(1)).findByOperation(OperationType.ADD, pageable);
        verify(calculatorRepository, never()).findAll(pageable);
    }

    @Test
    void getHistory_withOnlyDateRange_shouldCallFindByTimestampBetween() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 12, 31, 23, 59);
        Page<Operation> expectedPage = new PageImpl<>(List.of(new Operation()));
        when(calculatorRepository.findByTimestampBetween(start, end, pageable)).thenReturn(expectedPage);

        Page<Operation> result = historyService.getHistory(null, start, end, pageable);

        assertEquals(expectedPage, result);
        verify(calculatorRepository, times(1)).findByTimestampBetween(start, end, pageable);
    }

    @Test
    void getHistory_withOperationTypeAndDateRange_shouldCallFindByOperationAndTimestampBetween() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 6, 30, 23, 59);
        Page<Operation> expectedPage = new PageImpl<>(List.of(new Operation(), new Operation()));
        when(calculatorRepository.findByOperationAndTimestampBetween(
                OperationType.MULTIPLY, start, end, pageable)).thenReturn(expectedPage);

        Page<Operation> result = historyService.getHistory(OperationType.MULTIPLY, start, end, pageable);

        assertEquals(expectedPage, result);
        verify(calculatorRepository, times(1))
                .findByOperationAndTimestampBetween(OperationType.MULTIPLY, start, end, pageable);
    }

    @Test
    void getHistory_withStartDateButNoEndDate_shouldCallFindAll() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        Page<Operation> expectedPage = new PageImpl<>(List.of());
        when(calculatorRepository.findAll(pageable)).thenReturn(expectedPage);

        Page<Operation> result = historyService.getHistory(null, start, null, pageable);

        verify(calculatorRepository, times(1)).findAll(pageable);
    }

    @Test
    void getHistory_withEndDateButNoStartDate_shouldCallFindAll() {
        LocalDateTime end = LocalDateTime.of(2024, 12, 31, 23, 59);
        Page<Operation> expectedPage = new PageImpl<>(List.of());
        when(calculatorRepository.findAll(pageable)).thenReturn(expectedPage);

        Page<Operation> result = historyService.getHistory(null, null, end, pageable);

        verify(calculatorRepository, times(1)).findAll(pageable);
    }

    @Test
    void getOperationById_whenExists_shouldReturnPresentOptional() {
        Operation operation = new Operation();
        when(calculatorRepository.findById(1L)).thenReturn(Optional.of(operation));

        Optional<Operation> result = historyService.getOperationById(1L);

        assertTrue(result.isPresent());
        assertEquals(operation, result.get());
    }

    @Test
    void getOperationById_whenNotExists_shouldReturnEmptyOptional() {
        when(calculatorRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Operation> result = historyService.getOperationById(99L);

        assertFalse(result.isPresent());
    }

    @Test
    void existsById_whenExists_shouldReturnTrue() {
        when(calculatorRepository.existsById(1L)).thenReturn(true);

        assertTrue(historyService.existsById(1L));
    }

    @Test
    void existsById_whenNotExists_shouldReturnFalse() {
        when(calculatorRepository.existsById(999L)).thenReturn(false);

        assertFalse(historyService.existsById(999L));
    }

    @Test
    void deleteOperation_shouldDelegateToRepositoryDeleteById() {
        historyService.deleteOperation(5L);

        verify(calculatorRepository, times(1)).deleteById(5L);
    }

    @Test
    void deleteOperation_shouldNeverCallDeleteByIdForDifferentId() {
        historyService.deleteOperation(5L);

        verify(calculatorRepository, never()).deleteById(4L);
        verify(calculatorRepository, never()).deleteById(6L);
    }
}
