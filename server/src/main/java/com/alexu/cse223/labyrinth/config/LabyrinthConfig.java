package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration exposing domain beans.
 */
@Configuration
public class LabyrinthConfig {

    /**
     * Exposes the {@link GameRegistry} singleton as a Spring bean.
     */
    @Bean
    public GameRegistry gameRegistry() {
        // TODO: return GameRegistry.getInstance()
        throw new UnsupportedOperationException();
    }
}
