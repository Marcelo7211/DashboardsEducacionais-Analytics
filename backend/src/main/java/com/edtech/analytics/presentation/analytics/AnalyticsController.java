package com.edtech.analytics.presentation.analytics;

import com.edtech.analytics.application.analytics.AnalyticsApplicationService;
import com.edtech.analytics.application.analytics.AnalyticsEventResponseDto;
import com.edtech.analytics.application.analytics.DashboardMetricDto;
import com.edtech.analytics.presentation.common.ApiResponse;
import com.edtech.analytics.presentation.common.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsApplicationService analyticsApplicationService;

    public AnalyticsController(AnalyticsApplicationService analyticsApplicationService) {
        this.analyticsApplicationService = analyticsApplicationService;
    }

    @GetMapping("/metrics")
    public ApiResponse<List<DashboardMetricDto>> metrics() {
        return ApiResponse.ok(analyticsApplicationService.dashboardMetrics());
    }

    @GetMapping("/events")
    public ApiResponse<PageResponse<AnalyticsEventResponseDto>> events(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "eventDate"));
        return ApiResponse.ok(PageResponse.from(analyticsApplicationService.findEvents(pageable)));
    }
}
