package com.nexora.bank.customer_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(exclude = {
        UserDetailsServiceAutoConfiguration.class
})
@EnableAsync
@EnableFeignClients
public class NexoraBankCustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexoraBankCustomerServiceApplication.class, args);
    }

}
