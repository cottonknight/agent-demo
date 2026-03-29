package com.example.agentdemo.common.dto;

import java.util.List;

/**
 * Agent capability snapshot shown by the capabilities endpoint.
 */
public record CapabilityResponse(List<String> tools,
                                 ModelConfigSummary modelConfig,
                                 boolean ragEnabled,
                                 String knowledgePath,
                                 Integer knowledgeDocumentCount,
                                 Integer knowledgeSegmentCount) {
}
