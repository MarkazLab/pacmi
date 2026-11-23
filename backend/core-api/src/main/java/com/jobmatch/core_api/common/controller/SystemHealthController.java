package com.jobmatch.core_api.common.controller;

import com.jobmatch.core_api.common.service.SystemHealthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/system")
public class SystemHealthController {

    private final SystemHealthService healthService;

    public SystemHealthController(
            SystemHealthService healthService
    ) {
        this.healthService = healthService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {

        Map<String, Object> result =
                healthService.checkHealth();

        boolean isUp = "UP".equals(result.get("status"));

        return ResponseEntity
                .status(isUp
                        ? HttpStatus.OK
                        : HttpStatus.SERVICE_UNAVAILABLE)
                .body(result);
    }
}
