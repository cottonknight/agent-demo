package com.example.agentdemo.core.service;

import com.example.agentdemo.common.dto.SourceView;
import com.example.agentdemo.common.dto.ToolExecutionView;
import java.util.List;

/**
 * Internal application result used between the core and API modules.
 */
public record AgentAnswer(String sessionId,
                          String answer,
                          List<ToolExecutionView> toolCalls,
                          List<SourceView> sources) {
}
