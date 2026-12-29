package com.svi.service.impl;

import com.svi.constant.SuccessMessage;
import com.svi.dto.response.HealthResponse;
import com.svi.mapper.response.HealthResponseMapper;
import com.svi.service.HealthService;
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
