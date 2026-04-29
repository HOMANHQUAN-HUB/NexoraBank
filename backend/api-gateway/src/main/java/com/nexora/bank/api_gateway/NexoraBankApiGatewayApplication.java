package com.nexora.bank.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveUserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = {
        ReactiveUserDetailsServiceAutoConfiguration.class
})
public class NexoraBankApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexoraBankApiGatewayApplication.class, args);
    }

}
