package com.drgtn.land_router.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Retryer;
import feign.codec.Decoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Bean
    public Retryer feignRetryer(
            @Value("${feign.retry.period}") long period,
            @Value("${feign.retry.max-period}") long maxPeriod,
            @Value("${feign.retry.max-attempts}") int maxAttempts) {
        return new Retryer.Default(period, maxPeriod, maxAttempts);
    }

    @Bean
    public Decoder feignDecoder() {
        return (response, type) -> {
            try (var body = response.body().asInputStream()) {
                return OBJECT_MAPPER.readValue(body, OBJECT_MAPPER.constructType(type));
            }
        };
    }
}
