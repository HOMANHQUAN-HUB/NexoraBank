package com.nexora.bank.auth_service.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return JsonMapper.builder()
                .addModule(new JavaTimeModule())              // hỗ trợ Instant, LocalDateTime, v.v.
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS) // ghi ISO-8601 thay vì epoch millis
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES) // tránh lỗi khi JSON thừa field
                .build();
    }
}