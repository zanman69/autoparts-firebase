package com.example.vaadindashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.example.vaadindashboard.model")
@EnableJpaRepositories(basePackages = "com.example.vaadindashboard.repository")
public class VaadinDashboardApplication {
    public static void main(String[] args) {
        SpringApplication.run(VaadinDashboardApplication.class, args);
    }
}
