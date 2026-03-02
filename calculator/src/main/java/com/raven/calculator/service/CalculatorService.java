package com.raven.calculator.service;

import com.raven.calculator.entities.Operation;
import com.raven.calculator.model.CalculationRequest;
import com.raven.calculator.model.CalculationResponse;
import com.raven.calculator.repository.CalculatorRepository;
import com.raven.calculator.repository.UserRepository;
import com.raven.calculator.repository.mapper.OperatorMapper;
import jakarta.persistence.GenerationType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.function.BiFunction;


@Service
public class CalculatorService {
    private static final int SCALE = 10;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final MathContext MATH_CONTEXT = new MathContext(34, ROUNDING_MODE);
    private final CalculatorRepository calculatorRepository;
    private final OperatorMapper operatorMapper;

    public CalculatorService(CalculatorRepository calculatorRepository, OperatorMapper operatorMapper) {
        this.calculatorRepository = calculatorRepository;
        this.operatorMapper = operatorMapper;
    }

    public CalculationResponse calculate(CalculationRequest request){
        BiFunction<BigDecimal, BigDecimal,BigDecimal> operation = null;
        switch (request.getOperation().toString().toLowerCase()) {

            case "add":
                operation = (a,b ) -> a.add(b, MATH_CONTEXT)
                        .setScale(SCALE, ROUNDING_MODE);
                break;
            case "subtract":
                operation = (a,b ) ->  a.subtract(b, MATH_CONTEXT)
                        .setScale(SCALE, ROUNDING_MODE);
                break;
            case "multiply":
                operation = (a,b ) ->  a.multiply(b, MATH_CONTEXT)
                        .setScale(SCALE, ROUNDING_MODE);
                break;
            case "divide":
                operation = (a,b ) -> {
                if (b.compareTo(BigDecimal.ZERO) == 0) {
                    throw new ArithmeticException("No se puede dividir por cero");
                }
                return a.divide(b, SCALE, ROUNDING_MODE) ;
                };
                break;
            case "power":
                operation = (a,b) -> {try {
                    int exponent = b.intValueExact();
                    return a.pow(exponent, MATH_CONTEXT)
                            .setScale(SCALE, ROUNDING_MODE);
                } catch (ArithmeticException e) {
                    // Si b no es entero, usamos Math.pow
                    double powerResult = Math.pow(a.doubleValue(), b.doubleValue());
                    return BigDecimal.valueOf(powerResult)
                            .setScale(SCALE, ROUNDING_MODE);
                }};
                break;
            case "absolute":
                operation = (a,b) -> BigDecimal.valueOf(Math.abs(a.intValue()));
                break;
            case "modulo":
                operation = (a,b) ->
                {
                    if (b.compareTo(BigDecimal.ZERO) == 0) {
                        throw new ArithmeticException("No se puede calcular módulo con divisor cero");
                    }
                    return a.remainder(b, MATH_CONTEXT)
                            .setScale(SCALE, ROUNDING_MODE);
                };

                break;
            case "average":
                operation = (a,b) -> {
                    BigDecimal two = new BigDecimal("2");
                    return a.add(b, MATH_CONTEXT)
                            .divide(two, SCALE, ROUNDING_MODE);
                };
                break;

            case "percentage":
                operation = (a,b) -> {
                    BigDecimal hundred = new BigDecimal("100");
                    return a.multiply(b, MATH_CONTEXT)
                            .divide(hundred, SCALE, ROUNDING_MODE);
                };
                break;
            default:
                throw new IllegalArgumentException("Operación no válida: " + operation);
        }
        java.math.BigDecimal result =
                operation.apply(request.getOperandA(), request.getOperandB());


        CalculationResponse response = new CalculationResponse();
        response.setOperandA(request.getOperandA());
        response.setOperandB(request.getOperandB());
        response.setResult(result);
        response.setTimestamp(LocalDateTime.now());
        com.raven.calculator.entities.Operation entityoperation = operatorMapper.toOperator(response);
        entityoperation.setOperation(request.getOperation());
        entityoperation.setUserId(0l);
        calculatorRepository.save(entityoperation);
        return response;
    }


}