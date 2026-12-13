package com.example.calculator.service;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.example.calculator.model.Operation;
import com.example.calculator.strategy.CalculationStrategy;
import org.springframework.stereotype.Service;

@Service
public class CalculatorService {

    private final Map<Operation, CalculationStrategy> strategies;

    public CalculatorService(List<CalculationStrategy> strategies) {
        this.strategies = strategies.stream()
                .collect(Collectors.toUnmodifiableMap(CalculationStrategy::getOperation, Function.identity()));

        EnumSet<Operation> missing = EnumSet.allOf(Operation.class);
        missing.removeAll(this.strategies.keySet());
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing calculation strategies for " + missing);
        }
    }

    public BigDecimal calculate(BigDecimal firstOperand, BigDecimal secondOperand, Operation operation) {
        if (firstOperand == null) {
            throw new IllegalArgumentException("First operand must not be null");
        }
        if (secondOperand == null) {
            throw new IllegalArgumentException("Second operand must not be null");
        }
        if (operation == null) {
            throw new IllegalArgumentException("Operation must not be null");
        }

        return strategies.get(operation).calculate(firstOperand, secondOperand);
    }
}
