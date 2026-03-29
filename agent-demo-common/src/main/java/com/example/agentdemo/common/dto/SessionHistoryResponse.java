package com.example.agentdemo.common.dto;

import java.util.List;

/**
 * Session history endpoint response.
 */
public record SessionHistoryResponse(String sessionId, List<SessionMessageView> messages) {
}
