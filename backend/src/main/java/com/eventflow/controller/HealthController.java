package com.eventflow.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "Service status")
public class HealthController {
    private final JdbcTemplate jdbc;

    public HealthController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    @Operation(summary = "API and database status")
    public Map<String, Object> health() {
        String database = "UP";
        try {
            jdbc.queryForObject("select 1", Integer.class);
        } catch (RuntimeException ex) {
            database = "DOWN";
        }
        return Map.of("status", "UP", "database", database, "version", "1.0.0", "timestamp", Instant.now());
    }
}
