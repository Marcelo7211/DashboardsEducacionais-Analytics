package com.edtech.analytics.presentation.common;

import com.edtech.analytics.infrastructure.config.FrontendProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/integration")
public class IntegrationController {

    private final FrontendProperties frontendProperties;

    public IntegrationController(FrontendProperties frontendProperties) {
        this.frontendProperties = frontendProperties;
    }

    @GetMapping("/frontend")
    public ApiResponse<Map<String, String>> frontend() {
        return ApiResponse.ok(Map.of("baseUrl", frontendProperties.baseUrl()));
    }
}
