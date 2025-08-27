package com.example.vaadindashboard;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import com.example.vaadindashboard.util.DatabaseFixer;

@SpringBootApplication
@EntityScan(basePackages = "com.example.vaadindashboard.model")
@EnableJpaRepositories(basePackages = "com.example.vaadindashboard.repository")
@EnableTransactionManagement
public class VaadinDashboardApplication {
    public static void main(String[] args) {
        SpringApplication.run(VaadinDashboardApplication.class, args);
    }

    @Bean
    @Order(1)
    public CommandLineRunner runDatabaseFixer(DatabaseFixer databaseFixer) {
        return args -> {
            System.out.println("Running database fixer...");
            databaseFixer.fixAutoIncrement();
        };
    }
}
