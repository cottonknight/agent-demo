package com.example.agentdemo.api.controller;

import com.example.agentdemo.api.service.AgentApplicationService;
import com.example.agentdemo.common.dto.ChatRequest;
import com.example.agentdemo.common.dto.ChatResponse;
import com.example.agentdemo.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Main chat endpoint.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Chat")
public class ChatController {

    private final AgentApplicationService agentApplicationService;

    public ChatController(AgentApplicationService agentApplicationService) {
        this.agentApplicationService = agentApplicationService;
    }

    @PostMapping("/chat")
    @Operation(summary = "与研发知识助手对话")
    public ApiResponse<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ApiResponse.ok(agentApplicationService.chat(request));
    }
}
