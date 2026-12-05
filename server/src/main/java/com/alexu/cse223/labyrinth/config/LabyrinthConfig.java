package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration exposing the {@link GameRegistry} singleton as a managed bean.
 */
@Configuration
public class LabyrinthConfig {

    /**
     * Exposes the shared {@link GameRegistry#getInstance()} singleton to Spring DI.
     *
     * @return the {@link GameRegistry} singleton instance
     */
    @Bean
    public GameRegistry gameRegistry() {
        return GameRegistry.getInstance();
    }
}
