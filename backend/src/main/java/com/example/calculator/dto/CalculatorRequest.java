package com.example.calculator.dto;

import java.math.BigDecimal;

import com.example.calculator.model.Operation;
import jakarta.validation.constraints.NotNull;

public record CalculatorRequest(
        @NotNull(message = "First operand is required") BigDecimal firstOperand,
        @NotNull(message = "Second operand is required") BigDecimal secondOperand,
        @NotNull(message = "Operation is required") Operation operation) {

    public CalculatorRequest {
        checkScale(firstOperand);
        checkScale(secondOperand);
    }

    private static void checkScale(BigDecimal operand) {
        // A short scientific-notation token can still require enormous scale alignment.
        if (operand != null && (operand.scale() < -10_000 || operand.scale() > 10_000)) {
            throw new IllegalArgumentException("Operand scale must be between -10000 and 10000");
        }
    }
}
