package com.raven.calculator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.raven.calculator.entities.Operation;
import com.raven.calculator.enums.OperationType;
import com.raven.calculator.service.HistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class HistoryControllerTest {

    @Mock
    private HistoryService historyService;

    @InjectMocks
    private HistoryController historyController;

    private MockMvc mockMvc;

    private static final Pageable DEFAULT_PAGEABLE = PageRequest.of(0, 10);

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        mockMvc = MockMvcBuilders.standaloneSetup(historyController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    private Operation buildOperation(Long id, OperationType type) {
        Operation op = new Operation();
        op.setId(id);
        op.setOperation(type);
        op.setOperandA(new BigDecimal("10"));
        op.setOperandB(new BigDecimal("5"));
        op.setResult(new BigDecimal("15"));
        op.setUserId(0L);
        op.setTimestamp(LocalDateTime.now());
        return op;
    }

    private <T> Page<T> pageOf(List<T> content) {
        return new PageImpl<>(content, DEFAULT_PAGEABLE, content.size());
    }

    private <T> Page<T> emptyPage() {
        return new PageImpl<>(List.of(), DEFAULT_PAGEABLE, 0);
    }

    @Test
    void getHistory_withNoFilters_shouldReturn200WithPage() throws Exception {
        Operation op = buildOperation(1L, OperationType.ADD);
        Page<Operation> page = pageOf(List.of(op));

        when(historyService.getHistory(isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].operation").value("ADD"));
    }

    @Test
    void getHistory_withOperationTypeFilter_shouldPassItToService() throws Exception {
        Page<Operation> page = pageOf(List.of(buildOperation(1L, OperationType.MULTIPLY)));

        when(historyService.getHistory(eq(OperationType.MULTIPLY), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/history").param("operation", "MULTIPLY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].operation").value("MULTIPLY"));
    }

    @Test
    void getHistory_withDateRangeFilter_shouldPassDatesToService() throws Exception {
        Page<Operation> page = pageOf(List.of(buildOperation(2L, OperationType.DIVIDE)));

        when(historyService.getHistory(isNull(), any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/history")
                        .param("startDate", "2024-01-01T00:00:00")
                        .param("endDate", "2024-12-31T23:59:59"))
                .andExpect(status().isOk());

        verify(historyService).getHistory(
                isNull(), any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class));
    }

    @Test
    void getHistory_withAllFilters_shouldPassAllParametersToService() throws Exception {
        Page<Operation> page = emptyPage();

        when(historyService.getHistory(
                eq(OperationType.ADD), any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/history")
                        .param("operation", "ADD")
                        .param("startDate", "2024-01-01T00:00:00")
                        .param("endDate", "2024-06-30T23:59:59"))
                .andExpect(status().isOk());

        verify(historyService).getHistory(
                eq(OperationType.ADD),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(Pageable.class));
    }

    @Test
    void getHistory_withEmptyPage_shouldReturnEmptyContent() throws Exception {
        when(historyService.getHistory(any(), any(), any(), any(Pageable.class)))
                .thenReturn(emptyPage());

        mockMvc.perform(get("/api/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void getHistory_defaultPaginationParams_shouldApply() throws Exception {
        when(historyService.getHistory(any(), any(), any(), any(Pageable.class)))
                .thenReturn(emptyPage());

        mockMvc.perform(get("/api/history"))
                .andExpect(status().isOk());

        verify(historyService).getHistory(isNull(), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void getHistoryById_whenOperationExists_shouldReturn200WithOperation() throws Exception {
        Operation op = buildOperation(1L, OperationType.ADD);
        when(historyService.getOperationById(1L)).thenReturn(Optional.of(op));

        mockMvc.perform(get("/api/history/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.operation").value("ADD"));
    }

    @Test
    void getHistoryById_whenOperationNotFound_shouldReturn404WithErrorResponse() throws Exception {
        when(historyService.getOperationById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/history/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404"))
                .andExpect(jsonPath("$.message").value("Operation not found"))
                .andExpect(jsonPath("$.detail").value("[]"));
    }

    @Test
    void getHistoryById_shouldCallServiceWithCorrectId() throws Exception {
        when(historyService.getOperationById(42L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/history/42"));

        verify(historyService, times(1)).getOperationById(42L);
    }

    @Test
    void deleteHistory_whenOperationExists_shouldReturn200WithSuccessMessage() throws Exception {
        when(historyService.existsById(1L)).thenReturn(true);
        doNothing().when(historyService).deleteOperation(1L);

        mockMvc.perform(delete("/api/history/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("200"))
                .andExpect(jsonPath("$.message").value("Operation deleted successfully"))
                .andExpect(jsonPath("$.detail").value("[]"));

        verify(historyService, times(1)).deleteOperation(1L);
    }

    @Test
    void deleteHistory_whenOperationNotFound_shouldReturn404WithErrorMessage() throws Exception {
        when(historyService.existsById(55L)).thenReturn(false);

        mockMvc.perform(delete("/api/history/55"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404"))
                .andExpect(jsonPath("$.message").value("Operation not found"));

        verify(historyService, never()).deleteOperation(anyLong());
    }

    @Test
    void deleteHistory_shouldCallExistsBeforeDeleting() throws Exception {
        when(historyService.existsById(7L)).thenReturn(true);

        mockMvc.perform(delete("/api/history/7"));

        verify(historyService, times(1)).existsById(7L);
    }

    @Test
    void deleteHistory_whenNotExists_shouldNeverCallDelete() throws Exception {
        when(historyService.existsById(100L)).thenReturn(false);

        mockMvc.perform(delete("/api/history/100"));

        verify(historyService, never()).deleteOperation(anyLong());
    }
}
