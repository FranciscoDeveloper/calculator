package com.raven.calculator.service;

import com.raven.calculator.entities.Operation;
import com.raven.calculator.enums.OperationType;
import com.raven.calculator.repository.CalculatorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class HistoryService {

    private final CalculatorRepository calculatorRepository;

    public HistoryService(CalculatorRepository calculatorRepository) {
        this.calculatorRepository = calculatorRepository;
    }

    public Page<Operation> getHistory(
            OperationType operationType,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {

        if (operationType != null && startDate != null && endDate != null) {
            return calculatorRepository.findByOperationAndTimestampBetween(
                    operationType, startDate, endDate, pageable);
        } else if (operationType != null) {
            return calculatorRepository.findByOperation(operationType, pageable);
        } else if (startDate != null && endDate != null) {
            return calculatorRepository.findByTimestampBetween(startDate, endDate, pageable);
        }
        return calculatorRepository.findAll(pageable);
    }

    public Optional<Operation> getOperationById(Long id) {
        return calculatorRepository.findById(id);
    }

    public boolean existsById(Long id) {
        return calculatorRepository.existsById(id);
    }

    public void deleteOperation(Long id) {
        calculatorRepository.deleteById(id);
    }
}
