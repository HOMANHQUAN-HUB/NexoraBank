package com.nexora.bank.auth_service.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app.csp")
@Getter
@Setter
public class CspProperties {

    private List<String> directives;
    private boolean reportOnly = false;

    public String buildPolicy() {
        return String.join("; ", directives);
    }
}