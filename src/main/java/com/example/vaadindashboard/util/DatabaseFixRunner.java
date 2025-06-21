package com.example.vaadindashboard.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test") // Don't run during tests
public class DatabaseFixRunner implements CommandLineRunner {

    private final DatabaseFixer databaseFixer;

    public DatabaseFixRunner(DatabaseFixer databaseFixer) {
        this.databaseFixer = databaseFixer;
    }

    @Override
    public void run(String... args) {
        System.out.println("Attempting to fix database auto-increment...");
        try {
            databaseFixer.fixAutoIncrement();
            System.out.println("Database fix applied successfully!");
        } catch (Exception e) {
            System.err.println("Failed to apply database fix: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
