package com.dayafabricflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DayaFabricFlowApplication {
    public static void main(String[] args) {
        SpringApplication.run(DayaFabricFlowApplication.class, args);
    }
}
