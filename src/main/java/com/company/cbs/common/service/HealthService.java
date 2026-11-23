package com.company.cbs.common.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class HealthService {
    public Map<String, String> getApplicationStatus(){
        return Map.of(
                "application", "Core Banking System",
                "status", "UP",
                "message", "Application is running successfully"
        );
    }
}
