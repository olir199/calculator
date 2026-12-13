package com.example.calculator.controller;

import com.example.calculator.dto.CalculatorRequest;
import com.example.calculator.dto.CalculatorResponse;
import com.example.calculator.service.CalculatorService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calculator")
public class CalculatorController {

    private final CalculatorService service;

    public CalculatorController(CalculatorService service) {
        this.service = service;
    }

    @PostMapping(path = "/calculate", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public CalculatorResponse calculate(@Valid @RequestBody CalculatorRequest request) {
        return new CalculatorResponse(service.calculate(request.firstOperand(), request.secondOperand(),
                request.operation()));
    }
}
