package com.example.calculator.strategy.impl;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class SubtractStrategyTest {

    private final SubtractStrategy strategy = new SubtractStrategy();

    @ParameterizedTest
    @CsvSource({
            "7, 3, 4",
            "-7, -3, -4",
            "-7, 3, -10",
            "7, -3, 10",
            "0, 7, -7",
            "-7, 0, -7",
            "1.0000, 0.001, 0.999",
            "1E-80, 2E-80, -1E-80"
    })
    void subtractsSecondOperandFromFirstExactly(BigDecimal first, BigDecimal second, BigDecimal expected) {
        BigDecimal result = strategy.calculate(first, second);

        assertThat(result).isEqualByComparingTo(expected);
    }
}
