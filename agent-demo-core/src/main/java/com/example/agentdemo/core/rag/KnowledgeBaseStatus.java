package com.example.agentdemo.core.rag;

/**
 * Snapshot of the current in-memory knowledge base.
 */
public record KnowledgeBaseStatus(boolean enabled,
                                  String path,
                                  int documentCount,
                                  int segmentCount) {
}
