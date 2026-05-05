package com.dsi23;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.dsi23")
public class MarketplaceeApplication {
    public static void main(String[] args) {
        SpringApplication.run(MarketplaceeApplication.class, args);
    }
}