package com.example.agentdemo.common.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Main request payload for the chat endpoint.
 * The session identifier can be omitted by callers; the service will generate one for first-time conversations.
 */
public class ChatRequest {

    @NotBlank(message = "message cannot be blank")
    private String message;

    private String sessionId;

    /**
     * Defaults to true so learners can experience RAG immediately.
     * Passing false demonstrates the difference between a plain agent call and a retrieval-augmented call.
     */
    private Boolean useRag = Boolean.TRUE;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Boolean getUseRag() {
        return useRag;
    }

    public void setUseRag(Boolean useRag) {
        this.useRag = useRag;
    }
}
