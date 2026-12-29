package com.svi.tictactoespring.service.impl;

import com.svi.tictactoespring.constant.SuccessMessage;
import com.svi.tictactoespring.dto.response.HealthResponse;
import com.svi.tictactoespring.mapper.response.HealthResponseMapper;
import com.svi.tictactoespring.service.HealthService;
import org.springframework.stereotype.Service;

@Service
public class HealthServiceImpl implements HealthService {
    private final HealthResponseMapper healthResponseMapper;

    public HealthServiceImpl(HealthResponseMapper healthResponseMapper) {
        this.healthResponseMapper = healthResponseMapper;
    }

    @Override
    public HealthResponse getHealth() {
        return healthResponseMapper.toHealthResponse(SuccessMessage.HEALTH_OK.getMessage());
    }
}
