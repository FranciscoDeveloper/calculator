package com.raven.calculator.repository.mapper;

import com.raven.calculator.entities.Operation;
import com.raven.calculator.model.CalculationResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OperatorMapper {
    Operation toOperator(CalculationResponse calculationResponse);
}
