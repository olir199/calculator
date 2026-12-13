package com.example.calculator.strategy.impl;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class AddStrategyTest {

    private final AddStrategy strategy = new AddStrategy();

    @ParameterizedTest
    @CsvSource({
            "7, 3, 10",
            "-7, -3, -10",
            "-7, 3, -4",
            "7, -3, 4",
            "0, 0, 0",
            "0, -1.25, -1.25",
            "0.1, 0.2, 0.3",
            "12.3400, 0.006, 12.346",
            "1E-80, 9E-80, 1E-79"
    })
    void addsOperandsExactly(BigDecimal first, BigDecimal second, BigDecimal expected) {
        BigDecimal result = strategy.calculate(first, second);

        assertThat(result).isEqualByComparingTo(expected);
    }
}
