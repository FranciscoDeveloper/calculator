package com.raven.calculator.model;


import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CalculationResponse implements Serializable {

    private Long id;
    private String operation;
    private BigDecimal operandA;
    private BigDecimal operandB;
    private BigDecimal result;
    private LocalDateTime timestamp;

    private String userId;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public String getOperation() {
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

    public void setOperation(String operation) {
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

}
