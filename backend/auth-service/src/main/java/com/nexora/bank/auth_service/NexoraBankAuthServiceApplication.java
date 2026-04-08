package com.nexora.bank.auth_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class NexoraBankAuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexoraBankAuthServiceApplication.class, args);
    }

}
