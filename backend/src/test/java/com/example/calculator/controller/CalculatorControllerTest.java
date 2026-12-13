package com.example.calculator.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CalculatorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @CsvSource({"ADD, 15", "SUBTRACT, 9", "MULTIPLY, 36", "DIVIDE, 4"})
    void returnsCalculatedResult(String operation, int expected) throws Exception {
        String body = """
                {"firstOperand":12,"secondOperand":3,"operation":"%s"}
                """.formatted(operation);

        calculate(body)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").isNumber())
                .andExpect(jsonPath("$.result").value(expected));
    }

    @Test
    void rejectsDivisionByZero() throws Exception {
        calculate("""
                {"firstOperand":12,"secondOperand":0,"operation":"DIVIDE"}
                """).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"secondOperand\":3,\"operation\":\"ADD\"}",
            "{\"firstOperand\":null,\"secondOperand\":3,\"operation\":\"ADD\"}",
            "{\"firstOperand\":12,\"operation\":\"ADD\"}",
            "{\"firstOperand\":12,\"secondOperand\":null,\"operation\":\"ADD\"}"
    })
    void rejectsMissingOrNullOperand(String body) throws Exception {
        calculate(body).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"firstOperand\":12,\"secondOperand\":3}",
            "{\"firstOperand\":12,\"secondOperand\":3,\"operation\":\"POWER\"}"
    })
    void rejectsMissingOrUnsupportedOperation(String body) throws Exception {
        calculate(body).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        calculate("""
                {"firstOperand":12,"secondOperand":3,"operation":"ADD"
                """).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsNumericOperandSuppliedAsString() throws Exception {
        calculate("""
                {"firstOperand":"12","secondOperand":3,"operation":"ADD"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsOperandExceedingNumericTokenLimit() throws Exception {
        String body = """
                {"firstOperand":%s,"secondOperand":3,"operation":"ADD"}
                """.formatted("9".repeat(10_003));

        calculate(body).andExpect(status().isBadRequest());
    }

    private ResultActions calculate(String body) throws Exception {
        return mockMvc.perform(post("/api/calculator/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
