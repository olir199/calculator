package com.example.calculator.strategy;

import java.math.BigDecimal;

import com.example.calculator.model.Operation;

public interface CalculationStrategy {

    Operation getOperation();

    BigDecimal calculate(BigDecimal a, BigDecimal b);
}
