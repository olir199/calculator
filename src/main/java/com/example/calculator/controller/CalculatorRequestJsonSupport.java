package com.example.calculator.controller;

import java.math.BigDecimal;
import java.util.List;

import com.example.calculator.dto.CalculatorRequest;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Component
class CalculatorRequestJsonSupport implements WebMvcConfigurer {

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        for (HttpMessageConverter<?> converter : converters) {
            if (converter instanceof MappingJackson2HttpMessageConverter json) {
                ObjectMapper mapper = json.getObjectMapper().copy();
                var factory = mapper.getFactory();
                factory.setStreamReadConstraints(factory.streamReadConstraints().rebuild()
                        .maxNumberLength(10_002)
                        .maxDocumentLength(65_536)
                        .build());
                mapper.enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS,
                        DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
                mapper.coercionConfigFor(BigDecimal.class)
                        .setCoercion(CoercionInputShape.String, CoercionAction.Fail);
                json.registerObjectMappersForType(CalculatorRequest.class,
                        mappings -> mappings.put(MediaType.APPLICATION_JSON, mapper));
            }
        }
    }
}
