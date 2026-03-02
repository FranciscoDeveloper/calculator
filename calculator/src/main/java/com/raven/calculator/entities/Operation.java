package com.raven.calculator.entities;

import com.raven.calculator.enums.OperationType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "operation")
public class Operation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private OperationType operation;

    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal operandA;

    @Column(precision = 19, scale = 6)
    private BigDecimal operandB;

    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal result;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public Operation() {
    }

    public Operation(Long userId, OperationType operation, BigDecimal operandA,
                     BigDecimal operandB, BigDecimal result, LocalDateTime timestamp) {
        this.userId = userId;
        this.operation = operation;
        this.operandA = operandA;
        this.operandB = operandB;
        this.result = result;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public OperationType getOperation() {
        return operation;
    }

    public BigDecimal getOperandA() {
        return operandA;
    }

    public BigDecimal getOperandB() {
        return operandB;
    }

    public BigDecimal getResult() {
        return result;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setOperation(OperationType operation) {
        this.operation = operation;
    }

    public void setOperandA(BigDecimal operandA) {
        this.operandA = operandA;
    }

    public void setOperandB(BigDecimal operandB) {
        this.operandB = operandB;
    }

    public void setResult(BigDecimal result) {
        this.result = result;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @PrePersist
    public void prePersist() {
        this.timestamp = LocalDateTime.now();
    }
}