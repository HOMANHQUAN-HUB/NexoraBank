package com.nexora.bank.product_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = {
        UserDetailsServiceAutoConfiguration.class
})
public class NexoraBankProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexoraBankProductServiceApplication.class, args);
    }

}
