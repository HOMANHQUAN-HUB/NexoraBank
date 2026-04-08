package com.nexora.bank.auth_service.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app.cors")
@Getter
@Setter
public class CorsProperties {

    public List<String> allowedOrigins;
    public List<String> allowedMethods;
    public List<String> allowedHeaders;
    public Long maxAge;
}
