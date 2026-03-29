package com.example.agentdemo.api.controller;

import com.example.agentdemo.api.service.AgentApplicationService;
import com.example.agentdemo.common.dto.SessionHistoryResponse;
import com.example.agentdemo.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes conversation history for debugging and learning.
 */
@RestController
@RequestMapping("/api/sessions")
@Tag(name = "Sessions")
public class SessionController {

    private final AgentApplicationService agentApplicationService;

    public SessionController(AgentApplicationService agentApplicationService) {
        this.agentApplicationService = agentApplicationService;
    }

    @GetMapping("/{sessionId}/history")
    @Operation(summary = "查看会话历史")
    public ApiResponse<SessionHistoryResponse> history(@PathVariable String sessionId) {
        return ApiResponse.ok(agentApplicationService.history(sessionId));
    }
}
