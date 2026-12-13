package com.example.calculator.service;

import java.math.BigDecimal;
import java.util.List;

import com.example.calculator.model.Operation;
import com.example.calculator.strategy.impl.AddStrategy;
import com.example.calculator.strategy.impl.DivideStrategy;
import com.example.calculator.strategy.impl.MultiplyStrategy;
import com.example.calculator.strategy.impl.SubtractStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CalculatorLargeNumbersTest {

    private final CalculatorService service = new CalculatorService(List.of(
            new AddStrategy(), new SubtractStrategy(), new MultiplyStrategy(), new DivideStrategy()));

    @ParameterizedTest
    @ValueSource(ints = {19, 100, 1_000, 10_000})
    void carriesAcrossEveryIntegerDigit(int digits) {
        BigDecimal allNines = new BigDecimal("9".repeat(digits));
        BigDecimal nextPowerOfTen = new BigDecimal("1" + "0".repeat(digits));

        BigDecimal result = service.calculate(allNines, BigDecimal.ONE, Operation.ADD);

        assertThat(result).isEqualByComparingTo(nextPowerOfTen);
    }

    @Test
    void squaresATenThousandDigitNumberExactly() {
        int digits = 10_000;
        BigDecimal allNines = new BigDecimal("9".repeat(digits));
        // (10^n - 1)^2 = 10^(2n) - 2 * 10^n + 1.
        BigDecimal expected = new BigDecimal("9".repeat(digits - 1) + "8" + "0".repeat(digits - 1) + "1");

        BigDecimal result = service.calculate(allNines, allNines, Operation.MULTIPLY);

        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void subtractsNearlyIdenticalNegativeNumbersWithThousandsOfDigits() {
        String prefix = "-" + "8".repeat(9_999);
        BigDecimal first = new BigDecimal(prefix + "4");
        BigDecimal second = new BigDecimal(prefix + "7");

        BigDecimal result = service.calculate(first, second, Operation.SUBTRACT);

        assertThat(result).isEqualByComparingTo("3");
    }

    @Test
    void dividesTwoHugeNumbersWithACommonPowerOfTen() {
        String zeros = "0".repeat(9_999);
        BigDecimal numerator = new BigDecimal("-7" + zeros);
        BigDecimal denominator = new BigDecimal("2" + zeros);

        BigDecimal result = service.calculate(numerator, denominator, Operation.DIVIDE);

        assertThat(result).isEqualByComparingTo("-3.5");
    }

    @Test
    void carriesFromTheLastFractionalDigitThroughTheIntegerPart() {
        String integerPart = "9".repeat(4_000);
        BigDecimal first = new BigDecimal(integerPart + "." + "9".repeat(500));
        BigDecimal increment = new BigDecimal("0." + "0".repeat(499) + "1");
        BigDecimal expected = new BigDecimal("1" + "0".repeat(4_000));

        BigDecimal result = service.calculate(first, increment, Operation.ADD);

        assertThat(result).isEqualByComparingTo(expected);
    }
}
