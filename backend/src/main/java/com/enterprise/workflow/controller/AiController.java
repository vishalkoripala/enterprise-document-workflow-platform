package com.enterprise.workflow.controller;

import com.enterprise.workflow.dto.AiDashboardResponse;
import com.enterprise.workflow.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AnalyticsService analyticsService;

    public AiController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AiDashboardResponse> getAiDashboard() {
        return ResponseEntity.ok(analyticsService.getAiDashboardData());
    }
}
