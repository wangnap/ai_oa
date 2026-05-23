package com.mdkj.ai.oa.system.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.ok(Map.of(
                "service", "ai-oa",
                "status", "UP",
                "time", OffsetDateTime.now().toString()
        ));
    }
}
