package com.example.agentdemo.common.dto;

/**
 * Result returned after manually reloading the local knowledge base.
 */
public record KnowledgeReloadResponse(String message,
                                      String knowledgePath,
                                      Integer documentCount,
                                      Integer segmentCount) {
}
