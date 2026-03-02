package com.raven.calculator.model;

import com.raven.calculator.enums.OperationType;

import java.io.Serializable;
import java.math.BigDecimal;

public class CalculationRequest implements Serializable {
    private OperationType operation;
    private BigDecimal operandA;
    private BigDecimal operandB;

    public OperationType getOperation() {
        return operation;
    }

    public void setOperation(OperationType operation) {
        this.operation = operation;
    }

    public BigDecimal getOperandA() {
        return operandA;
    }

    public void setOperandA(BigDecimal operandA) {
        this.operandA = operandA;
    }

    public BigDecimal getOperandB() {
        return operandB;
    }

    public void setOperandB(BigDecimal operandB) {
        this.operandB = operandB;
    }
}
