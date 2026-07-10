package com.enterprise.workflow.controller;

import com.enterprise.workflow.dto.AnalyticsSummary;
import com.enterprise.workflow.dto.ChartDataResponse;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.service.AnalyticsService;
import com.enterprise.workflow.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserService userService;

    public AnalyticsController(AnalyticsService analyticsService, UserService userService) {
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummary> getSummary(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User user = userService.findByEmail(userDetails.getUsername());
        return ResponseEntity.ok(analyticsService.getSummary(user));
    }

    @GetMapping("/charts")
    public ResponseEntity<ChartDataResponse> getCharts(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User user = userService.findByEmail(userDetails.getUsername());
        return ResponseEntity.ok(analyticsService.getChartData(user));
    }
}
