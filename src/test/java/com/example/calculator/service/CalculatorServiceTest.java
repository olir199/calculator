package com.example.calculator.service;

import java.math.BigDecimal;
import java.util.List;

import com.example.calculator.model.Operation;
import com.example.calculator.strategy.CalculationStrategy;
import com.example.calculator.strategy.impl.AddStrategy;
import com.example.calculator.strategy.impl.DivideStrategy;
import com.example.calculator.strategy.impl.MultiplyStrategy;
import com.example.calculator.strategy.impl.SubtractStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CalculatorServiceTest {

    private final CalculatorService service = new CalculatorService(List.of(
            new MultiplyStrategy(), new DivideStrategy(), new AddStrategy(), new SubtractStrategy()));

    @ParameterizedTest
    @CsvSource({"ADD, 15", "SUBTRACT, 9", "MULTIPLY, 36", "DIVIDE, 4"})
    void selectsTheStrategyRegisteredForTheOperation(Operation operation, BigDecimal expected) {
        BigDecimal first = new BigDecimal("12");
        BigDecimal second = new BigDecimal("3");

        BigDecimal result = service.calculate(first, second, operation);

        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void passesOperandsInOrderAndReturnsTheResultFromTheStrategy() {
        BigDecimal first = new BigDecimal("-2.75");
        BigDecimal second = new BigDecimal("1.5");
        BigDecimal strategyResult = new BigDecimal("42");
        CalculationStrategy subtract = mock(CalculationStrategy.class);
        when(subtract.getOperation()).thenReturn(Operation.SUBTRACT);
        when(subtract.calculate(first, second)).thenReturn(strategyResult);
        CalculatorService calculator = new CalculatorService(List.of(
                new AddStrategy(), subtract, new MultiplyStrategy(), new DivideStrategy()));

        BigDecimal result = calculator.calculate(first, second, Operation.SUBTRACT);

        verify(subtract).calculate(first, second);
        assertThat(result).isEqualByComparingTo(strategyResult);
    }

    @ParameterizedTest
    @CsvSource({
            ", 1, ADD, First operand",
            "1, , MULTIPLY, Second operand",
            "1, 2, , Operation"
    })
    void identifiesTheNullArgument(BigDecimal first, BigDecimal second, Operation operation, String argument) {
        assertThatThrownBy(() -> service.calculate(first, second, operation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(argument)
                .hasMessageContaining("null");
    }

    @Test
    void rejectsDuplicateStrategiesAtConstruction() {
        List<CalculationStrategy> strategies = List.of(new AddStrategy(), new SubtractStrategy(),
                new MultiplyStrategy(), new DivideStrategy(), new AddStrategy());

        assertThatThrownBy(() -> new CalculatorService(strategies))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate")
                .hasMessageContaining("ADD");
    }

    @Test
    void identifiesEachMissingStrategyAtConstruction() {
        List<CalculationStrategy> strategies = List.of(new SubtractStrategy(), new AddStrategy());

        assertThatThrownBy(() -> new CalculatorService(strategies))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Missing")
                .hasMessageContaining("DIVIDE")
                .hasMessageContaining("MULTIPLY");
    }
}
