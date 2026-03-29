package com.example.agentdemo.common.dto;

/**
 * Tool execution details surfaced to API consumers.
 */
public record ToolExecutionView(String name, String arguments, String result, boolean failed) {
}
