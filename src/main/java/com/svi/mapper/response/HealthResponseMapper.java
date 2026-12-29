package com.svi.mapper.response;

import com.svi.dto.response.HealthResponse;
import org.springframework.stereotype.Component;

@Component
public class HealthResponseMapper {
    public HealthResponse toHealthResponse(String message) {
        return new HealthResponse(message);
    }
}
