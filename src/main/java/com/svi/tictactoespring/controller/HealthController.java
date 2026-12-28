package com.svi.tictactoespring.controller;

import com.svi.tictactoespring.dto.response.HealthResponse;
import org.springframework.http.ResponseEntity;

public interface HealthController {
    ResponseEntity<HealthResponse> getHealth();
}
