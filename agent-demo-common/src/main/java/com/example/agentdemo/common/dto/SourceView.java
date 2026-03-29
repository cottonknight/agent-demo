package com.example.agentdemo.common.dto;

/**
 * Minimal view of a retrieved knowledge snippet.
 */
public record SourceView(String source, String segment, Integer rank) {
}
