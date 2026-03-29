package com.example.agentdemo.core.service;

import com.example.agentdemo.common.config.AgentAiProperties;
import com.example.agentdemo.common.dto.CapabilityResponse;
import com.example.agentdemo.common.dto.ModelConfigSummary;
import com.example.agentdemo.core.rag.KnowledgeBaseService;
import com.example.agentdemo.core.rag.KnowledgeBaseStatus;
import java.util.List;

/**
 * Produces a summary of the current agent capabilities for Swagger demos and diagnostics.
 */
public class AgentCapabilityService {

    private static final List<String> TOOLS = List.of(
            "RequirementAnalysisTool",
            "ApiDesignTool",
            "TechOptionTool");

    private final AgentAiProperties aiProperties;
    private final KnowledgeBaseService knowledgeBaseService;

    public AgentCapabilityService(AgentAiProperties aiProperties, KnowledgeBaseService knowledgeBaseService) {
        this.aiProperties = aiProperties;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    public CapabilityResponse describe() {
        KnowledgeBaseStatus status = knowledgeBaseService.currentStatus();
        return new CapabilityResponse(
                TOOLS,
                new ModelConfigSummary(aiProperties.getBaseUrl(), aiProperties.getChatModel(), aiProperties.getEmbeddingModel()),
                status.enabled(),
                status.path(),
                status.documentCount(),
                status.segmentCount());
    }
}
