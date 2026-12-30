package com.svi.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ApplicationConfigurationTest {
    @Autowired
    private CorsConfig corsConfig;

    @Autowired
    private StorageConfig storageConfig;

    @Test
    void applicationPropertiesProvideStorageAndCorsSettings() {
        assertEquals(List.of("http://localhost:5173", "http://127.0.0.1:5173"), corsConfig.getAllowedOrigins());
        assertEquals("textdb", storageConfig.getRootPath().getFileName().toString());
    }
}
