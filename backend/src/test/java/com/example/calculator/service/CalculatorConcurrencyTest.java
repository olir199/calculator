package com.example.calculator.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.example.calculator.model.Operation;
import com.example.calculator.strategy.impl.AddStrategy;
import com.example.calculator.strategy.impl.DivideStrategy;
import com.example.calculator.strategy.impl.MultiplyStrategy;
import com.example.calculator.strategy.impl.SubtractStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.assertj.core.api.Assertions.assertThat;

class CalculatorConcurrencyTest {

    private static final int WORKERS = 16;
    private static final int TASKS = 10_000;

    private record Calculation(Operation operation, BigDecimal first, BigDecimal second, BigDecimal expected) {

        static Calculation forTask(int index) {
            String whole = "123456789012345678901234567890" + index;
            BigDecimal first = new BigDecimal("-" + whole + ".25");

            // Construct expected decimal digits directly, independently of the service.
            return switch (index % 4) {
                case 0 -> new Calculation(Operation.ADD, first, new BigDecimal("0.20"),
                        new BigDecimal("-" + whole + ".05"));
                case 1 -> new Calculation(Operation.SUBTRACT, first, new BigDecimal("0.50"),
                        new BigDecimal("-" + whole + ".75"));
                case 2 -> new Calculation(Operation.MULTIPLY, first, new BigDecimal("-100"),
                        new BigDecimal(whole + "25"));
                default -> new Calculation(Operation.DIVIDE, first, new BigDecimal("-0.1"),
                        new BigDecimal(whole + "2.5"));
            };
        }
    }

    @Test
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    void sharedServiceReturnsTheExpectedResultForEveryConcurrentCalculation() throws Exception {
        CalculatorService service = new CalculatorService(List.of(
                new AddStrategy(), new SubtractStrategy(), new MultiplyStrategy(), new DivideStrategy()));
        ExecutorService pool = Executors.newFixedThreadPool(WORKERS);
        CountDownLatch ready = new CountDownLatch(WORKERS);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<BigDecimal>> results = new ArrayList<>(TASKS);
        List<Calculation> calculations = new ArrayList<>(TASKS);

        try {
            for (int index = 0; index < TASKS; index++) {
                Calculation calculation = Calculation.forTask(index);
                calculations.add(calculation);
                results.add(pool.submit(() -> {
                    ready.countDown();
                    start.await();
                    return service.calculate(calculation.first(), calculation.second(), calculation.operation());
                }));
            }

            assertThat(ready.await(10, TimeUnit.SECONDS)).as("all workers reached the start gate").isTrue();
            start.countDown();

            for (int index = 0; index < TASKS; index++) {
                Calculation calculation = calculations.get(index);
                BigDecimal actual = results.get(index).get();
                assertThat(actual).as("task %d (%s)", index, calculation.operation())
                        .isEqualByComparingTo(calculation.expected());
            }
        } finally {
            pool.shutdownNow();
            assertThat(pool.awaitTermination(5, TimeUnit.SECONDS)).as("workers terminated").isTrue();
        }
    }
}
