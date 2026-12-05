package com.alexu.cse223.labyrinth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Labyrinth of Alexandria Spring Boot server.
 */
@SpringBootApplication
public class LabyrinthApplication {

    /**
     * Launches the Spring Boot application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(LabyrinthApplication.class, args);
    }
}
