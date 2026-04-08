package com.nexora.bank.auth_service.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app.security")
@Getter
@Setter
public class SecurityProperties {

    public List<String> publicUrls;
    public List<String> protectedUrls;

    public String[] getPublicUrlsAsArray() {
        return publicUrls.toArray(new String[0]);
    }

    public String[] getProtectedUrlsAsArray() {
        return protectedUrls.toArray(new String[0]);
    }
}
