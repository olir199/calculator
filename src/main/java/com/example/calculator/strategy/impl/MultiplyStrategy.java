package com.example.calculator.strategy.impl;

import java.math.BigDecimal;

import com.example.calculator.model.Operation;
import com.example.calculator.strategy.CalculationStrategy;
import org.springframework.stereotype.Component;

@Component
public class MultiplyStrategy implements CalculationStrategy {

    @Override
    public Operation getOperation() {
        return Operation.MULTIPLY;
    }

    @Override
    public BigDecimal calculate(BigDecimal a, BigDecimal b) {
        return a.multiply(b);
    }
}
