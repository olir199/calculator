package com.example.calculator.strategy.impl;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DivideStrategyTest {

    private final DivideStrategy strategy = new DivideStrategy();

    @ParameterizedTest
    @CsvSource({
            "8, 4, 2",
            "-8, -4, 2",
            "-8, 4, -2",
            "8, -4, -2",
            "0.000, -4, 0",
            "1.200, 0.08, 15",
            "1, 3, 0.3333333333",
            "2, 3, 0.6666666667",
            "1E-80, 2E-80, 0.5",
            "0.00000000005, 1, 0.0000000001",
            "-0.00000000005, 1, -0.0000000001",
            "0.000000000049, 1, 0",
            "1.12345678905, 1, 1.1234567891"
    })
    void dividesAndRoundsToTenPlacesWhenNeeded(BigDecimal first, BigDecimal second, BigDecimal expected) {
        BigDecimal result = strategy.calculate(first, second);

        assertThat(result).isEqualByComparingTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.0", "0.000"})
    void rejectsZeroDivisorsRegardlessOfScale(String zero) {
        BigDecimal divisor = new BigDecimal(zero);

        assertThatThrownBy(() -> strategy.calculate(BigDecimal.ONE, divisor))
                .isInstanceOf(ArithmeticException.class)
                .hasMessageContaining("zero");
    }

    @ParameterizedTest
    @CsvSource({"2.500, 2, 1.25, 2", "8.000, 4, 2, 0", "0.000, 2, 0, 0"})
    void stripsTrailingZeros(BigDecimal first, BigDecimal second, BigDecimal expected, int expectedScale) {
        BigDecimal result = strategy.calculate(first, second);

        assertThat(result).isEqualByComparingTo(expected);
        assertThat(result.scale()).isEqualTo(expectedScale);
    }
}
