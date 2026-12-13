package com.example.calculator.service;

import java.math.BigDecimal;

import com.example.calculator.model.Operation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CalculatorServiceIntegrationTest {

    @Test
    void springManagedServiceCalculatesWithAllFourStrategies(@Autowired CalculatorService service) {
        BigDecimal first = new BigDecimal("7.5");
        BigDecimal second = new BigDecimal("2");

        assertThat(service.calculate(first, second, Operation.ADD)).isEqualByComparingTo("9.5");
        assertThat(service.calculate(first, second, Operation.SUBTRACT)).isEqualByComparingTo("5.5");
        assertThat(service.calculate(first, second, Operation.MULTIPLY)).isEqualByComparingTo("15");
        assertThat(service.calculate(first, second, Operation.DIVIDE)).isEqualByComparingTo("3.75");
    }
}
