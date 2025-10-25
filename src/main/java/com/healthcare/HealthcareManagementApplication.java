package com.healthcare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import com.healthcare.service.AuthService;

@SpringBootApplication
public class HealthcareManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthcareManagementApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(AuthService authService) {
        return args -> {
            authService.ensureBaseRoles();
            authService.ensureDefaultAdmin("Admin", "admin@hc.com", "admin@123");
        };
    }
}
