package com.svi.tictactoespring.controller.impl;

import com.svi.tictactoespring.controller.HealthController;
import com.svi.tictactoespring.dto.response.HealthResponse;
import com.svi.tictactoespring.service.HealthService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/health")
public class HealthControllerImpl implements HealthController {
    private final HealthService healthService;

    public HealthControllerImpl(HealthService healthService) {
        this.healthService = healthService;
    }

    @Override
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HealthResponse> getHealth() {
        return ResponseEntity.ok(healthService.getHealth());
    }
}
