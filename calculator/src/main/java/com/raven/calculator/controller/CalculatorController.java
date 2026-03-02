package com.raven.calculator.controller;

import com.raven.calculator.model.CalculationRequest;
import com.raven.calculator.model.CalculationResponse;
import com.raven.calculator.service.CalculatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController()
@RequestMapping("/api")

public class CalculatorController {

    private final CalculatorService calculatorService;

    public CalculatorController(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }
    @PostMapping(path = "calculate")
    public ResponseEntity<CalculationResponse> operacion(
                            @RequestBody CalculationRequest request){
        CalculationResponse response
                =this.calculatorService.calculate(request);
        return ResponseEntity.status(201).body(response);
    }




}
