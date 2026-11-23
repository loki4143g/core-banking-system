package com.company.cbs.common.controller;

import com.company.cbs.common.service.HealthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    private final HealthService healthService;

    public HealthController(HealthService healthService){
        this.healthService = healthService;
    }
    @GetMapping("/health")
    public Map<String, String> healthCheck(){
        return healthService.getApplicationStatus();
    }
}
