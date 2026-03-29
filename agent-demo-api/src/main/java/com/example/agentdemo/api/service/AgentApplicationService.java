package com.example.agentdemo.api.service;

import com.example.agentdemo.common.dto.CapabilityResponse;
import com.example.agentdemo.common.dto.ChatRequest;
import com.example.agentdemo.common.dto.ChatResponse;
import com.example.agentdemo.common.dto.KnowledgeReloadResponse;
import com.example.agentdemo.common.dto.SessionHistoryResponse;
import com.example.agentdemo.common.exception.BusinessException;
import com.example.agentdemo.core.memory.SessionMemoryManager;
import com.example.agentdemo.core.rag.KnowledgeBaseService;
import com.example.agentdemo.core.rag.KnowledgeBaseStatus;
import com.example.agentdemo.core.service.AgentAnswer;
import com.example.agentdemo.core.service.AgentCapabilityService;
import com.example.agentdemo.core.service.DeveloperAssistantGateway;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Coordinates request DTOs and core services.
 * This layer keeps controllers thin and makes API behavior easier to test in isolation.
 */
@Service
public class AgentApplicationService {

    private final DeveloperAssistantGateway developerAssistantGateway;
    private final SessionMemoryManager sessionMemoryManager;
    private final KnowledgeBaseService knowledgeBaseService;
    private final AgentCapabilityService agentCapabilityService;

    public AgentApplicationService(DeveloperAssistantGateway developerAssistantGateway,
                                   SessionMemoryManager sessionMemoryManager,
                                   KnowledgeBaseService knowledgeBaseService,
                                   AgentCapabilityService agentCapabilityService) {
        this.developerAssistantGateway = developerAssistantGateway;
        this.sessionMemoryManager = sessionMemoryManager;
        this.knowledgeBaseService = knowledgeBaseService;
        this.agentCapabilityService = agentCapabilityService;
    }

    public ChatResponse chat(ChatRequest request) {
        if (request == null) {
            throw new BusinessException("request body is required");
        }
        String sessionId = StringUtils.hasText(request.getSessionId())
                ? request.getSessionId()
                : UUID.randomUUID().toString();

        AgentAnswer answer = developerAssistantGateway.ask(
                sessionId,
                request.getMessage(),
                request.getUseRag() == null || request.getUseRag());

        return new ChatResponse(answer.sessionId(), answer.answer(), answer.toolCalls(), answer.sources());
    }

    public SessionHistoryResponse history(String sessionId) {
        return new SessionHistoryResponse(sessionId, sessionMemoryManager.history(sessionId));
    }

    public KnowledgeReloadResponse reloadKnowledge() {
        KnowledgeBaseStatus status = knowledgeBaseService.reload();
        return new KnowledgeReloadResponse(
                "knowledge base reloaded",
                status.path(),
                status.documentCount(),
                status.segmentCount());
    }

    public CapabilityResponse capabilities() {
        return agentCapabilityService.describe();
    }
}
