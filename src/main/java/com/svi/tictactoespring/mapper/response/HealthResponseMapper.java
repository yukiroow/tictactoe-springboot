package com.svi.tictactoespring.mapper.response;

import com.svi.tictactoespring.dto.response.HealthResponse;
import org.springframework.stereotype.Component;

@Component
public class HealthResponseMapper {
    public HealthResponse toHealthResponse(String message) {
        return new HealthResponse(message);
    }
}
