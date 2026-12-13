package com.example.calculator.strategy.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.example.calculator.model.Operation;
import com.example.calculator.strategy.CalculationStrategy;
import org.springframework.stereotype.Component;

@Component
public class DivideStrategy implements CalculationStrategy {

    private static final int DIVISION_SCALE = 10;

    @Override
    public Operation getOperation() {
        return Operation.DIVIDE;
    }

    @Override
    public BigDecimal calculate(BigDecimal a, BigDecimal b) {
        if (b.signum() == 0) {
            throw new ArithmeticException("Cannot divide by zero");
        }
        return a.divide(b, DIVISION_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
    }
}
