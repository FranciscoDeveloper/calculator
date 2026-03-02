package com.raven.calculator.repository;

import com.raven.calculator.entities.Operation;
import com.raven.calculator.enums.OperationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface CalculatorRepository extends JpaRepository<Operation, Long> {

    Page<Operation> findByOperation(OperationType operation, Pageable pageable);

    Page<Operation> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    Page<Operation> findByOperationAndTimestampBetween(
            OperationType operation,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable
    );
}
