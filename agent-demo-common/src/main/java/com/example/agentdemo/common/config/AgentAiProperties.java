package com.example.agentdemo.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Centralizes all model-related configuration so the API module only exposes a stable configuration contract,
 * while the core module decides how to instantiate LangChain4j models.
 */
@Validated
@ConfigurationProperties(prefix = "agent.ai")
public class AgentAiProperties {

    /**
     * OpenAI-compatible base URL.
     * Examples include the official OpenAI endpoint or an internal gateway that follows the same protocol.
     */
    private String baseUrl;

    /**
     * API key used by the chat and embedding models.
     */
    private String apiKey;

    /**
     * Chat model name used by the agent.
     */
    private String chatModel;

    /**
     * Embedding model name used by the lightweight RAG pipeline.
     */
    private String embeddingModel;

    /**
     * A moderate temperature keeps the demo deterministic enough for learning while still allowing tool selection.
     */
    private Double temperature = 0.2D;

    /**
     * Upper bound for generated tokens per answer.
     */
    private Integer maxTokens = 1_200;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getChatModel() {
        return chatModel;
    }

    public void setChatModel(String chatModel) {
        this.chatModel = chatModel;
    }

    public String getEmbeddingModel() {
        return embeddingModel;
    }

    public void setEmbeddingModel(String embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }
}
