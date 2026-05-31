package com.devinsights;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DeveloperProductivityInsightsApplication {
    public static void main(String[] args) {
        SpringApplication.run(DeveloperProductivityInsightsApplication.class, args);
    }
}
