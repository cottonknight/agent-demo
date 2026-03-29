package com.example.agentdemo.core.service;

/**
 * Stable interface consumed by the API layer.
 * The controller never talks directly to LangChain4j classes.
 */
public interface DeveloperAssistantGateway {

    AgentAnswer ask(String sessionId, String message, boolean useRag);
}
