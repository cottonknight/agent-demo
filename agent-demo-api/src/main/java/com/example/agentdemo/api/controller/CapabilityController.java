package com.example.agentdemo.api.controller;

import com.example.agentdemo.api.service.AgentApplicationService;
import com.example.agentdemo.common.dto.CapabilityResponse;
import com.example.agentdemo.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Diagnostics endpoint listing tools, models and RAG status.
 */
@RestController
@RequestMapping("/api/agent")
@Tag(name = "Capabilities")
public class CapabilityController {

    private final AgentApplicationService agentApplicationService;

    public CapabilityController(AgentApplicationService agentApplicationService) {
        this.agentApplicationService = agentApplicationService;
    }

    @GetMapping("/capabilities")
    @Operation(summary = "查看Agent能力概览")
    public ApiResponse<CapabilityResponse> capabilities() {
        return ApiResponse.ok(agentApplicationService.capabilities());
    }
}
