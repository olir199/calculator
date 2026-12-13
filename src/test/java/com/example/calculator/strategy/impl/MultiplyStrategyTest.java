package com.example.calculator.strategy.impl;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class MultiplyStrategyTest {

    private final MultiplyStrategy strategy = new MultiplyStrategy();

    @ParameterizedTest
    @CsvSource({
            "7, 3, 21",
            "-7, -3, 21",
            "-7, 3, -21",
            "7, -3, -21",
            "0, -7, 0",
            "-7, 0.000, 0",
            "1.200, 0.03, 0.036",
            "2E-80, 3E-80, 6E-160"
    })
    void multipliesOperandsExactly(BigDecimal first, BigDecimal second, BigDecimal expected) {
        BigDecimal result = strategy.calculate(first, second);

        assertThat(result).isEqualByComparingTo(expected);
    }
}
