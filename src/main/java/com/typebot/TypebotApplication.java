package com.typebot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableScheduling
@EnableCaching
@EnableJpaAuditing
public class TypebotApplication {
    public static void main(String[] args) {
        SpringApplication.run(TypebotApplication.class, args);
        System.out.println("========================================");
        System.out.println("✓ TypeBot Application Started");
        System.out.println("✓ API: http://localhost:8080");
        System.out.println("✓ Prometheus: http://localhost:8080/actuator/prometheus");
        System.out.println("========================================");
    }
}
