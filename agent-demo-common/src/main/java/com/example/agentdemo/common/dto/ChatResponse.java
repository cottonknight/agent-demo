package com.example.agentdemo.common.dto;

import java.util.List;

/**
 * Response returned to API callers.
 * It deliberately exposes tool calls and sources so the demo is easier to observe during learning and interviews.
 */
public class ChatResponse {

    private String sessionId;
    private String answer;
    private List<ToolExecutionView> toolCalls;
    private List<SourceView> sources;

    public ChatResponse() {
    }

    public ChatResponse(String sessionId, String answer, List<ToolExecutionView> toolCalls, List<SourceView> sources) {
        this.sessionId = sessionId;
        this.answer = answer;
        this.toolCalls = toolCalls;
        this.sources = sources;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<ToolExecutionView> getToolCalls() {
        return toolCalls;
    }

    public void setToolCalls(List<ToolExecutionView> toolCalls) {
        this.toolCalls = toolCalls;
    }

    public List<SourceView> getSources() {
        return sources;
    }

    public void setSources(List<SourceView> sources) {
        this.sources = sources;
    }
}
