package com.jobmatch.core_api.common.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class SystemHealthService {
    private final JdbcTemplate jdbcTemplate;
    private final RestClient aiRestClient;

    public SystemHealthService(
            JdbcTemplate jdbcTemplate,
            RestClient aiRestClient
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.aiRestClient = aiRestClient;
    }

    public Map<String, Object> checkHealth() {

        Map<String, Object> services = new LinkedHashMap<>();

        boolean databaseStatus = checkDatabase();
        boolean aiStatus = checkAiService();

        services.put("database", Map.of(
                "status", databaseStatus ? "UP" : "DOWN"
        ));

        services.put("ai-service", Map.of(
                "status", aiStatus ? "UP" : "DOWN"
        ));

        boolean allUp = databaseStatus && aiStatus;

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("application", "core-api");
        response.put("status", allUp ? "UP" : "DEGRADED");
        response.put("services", services);

        return response;
    }

    private boolean checkDatabase() {
        try {
            Integer result = jdbcTemplate.queryForObject(
                    "SELECT 1",
                    Integer.class
            );

            return result != null && result == 1;

        } catch (Exception exception) {
            return false;
        }
    }

    private boolean checkAiService() {
        try {
            Map<?, ?> response = aiRestClient
                    .get()
                    .uri("/health")
                    .retrieve()
                    .body(Map.class);

            return response != null
                    && "UP".equals(response.get("status"));

        } catch (Exception exception) {
            return false;
        }
    }
}
