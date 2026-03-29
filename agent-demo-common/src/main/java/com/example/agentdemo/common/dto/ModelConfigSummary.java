package com.example.agentdemo.common.dto;

/**
 * Public-facing subset of model configuration.
 * Sensitive values like API keys are intentionally excluded.
 */
public record ModelConfigSummary(String baseUrl, String chatModel, String embeddingModel) {
}
