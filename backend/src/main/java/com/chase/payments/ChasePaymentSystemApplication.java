package com.chase.payments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main Application Class
 * Chase for Business ACH Payment System
 */
@SpringBootApplication
@EnableAsync
public class ChasePaymentSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChasePaymentSystemApplication.class, args);
    }
}

