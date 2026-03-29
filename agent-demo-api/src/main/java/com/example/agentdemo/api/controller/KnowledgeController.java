package com.example.agentdemo.api.controller;

import com.example.agentdemo.api.service.AgentApplicationService;
import com.example.agentdemo.common.dto.KnowledgeReloadResponse;
import com.example.agentdemo.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operational endpoint for reloading local knowledge files.
 */
@RestController
@RequestMapping("/api/knowledge")
@Tag(name = "Knowledge")
public class KnowledgeController {

    private final AgentApplicationService agentApplicationService;

    public KnowledgeController(AgentApplicationService agentApplicationService) {
        this.agentApplicationService = agentApplicationService;
    }

    @PostMapping("/reload")
    @Operation(summary = "重新加载本地知识库")
    public ApiResponse<KnowledgeReloadResponse> reload() {
        return ApiResponse.ok(agentApplicationService.reloadKnowledge());
    }
}
