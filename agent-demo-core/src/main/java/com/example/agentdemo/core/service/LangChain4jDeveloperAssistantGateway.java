package com.example.agentdemo.core.service;

import com.example.agentdemo.common.dto.SourceView;
import com.example.agentdemo.common.dto.ToolExecutionView;
import com.example.agentdemo.core.assistant.DeveloperKnowledgeAssistant;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.tool.ToolExecution;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.util.StringUtils;

/**
 * Adapts LangChain4j AI Services into a stable gateway interface.
 * Two AI service instances are injected so the caller can switch RAG on or off per request.
 */
public class LangChain4jDeveloperAssistantGateway implements DeveloperAssistantGateway {

    private final DeveloperKnowledgeAssistant ragAssistant;
    private final DeveloperKnowledgeAssistant plainAssistant;

    public LangChain4jDeveloperAssistantGateway(
            @Qualifier("ragDeveloperAssistant") DeveloperKnowledgeAssistant ragAssistant,
            @Qualifier("plainDeveloperAssistant") DeveloperKnowledgeAssistant plainAssistant) {
        this.ragAssistant = ragAssistant;
        this.plainAssistant = plainAssistant;
    }

    @Override
    public AgentAnswer ask(String sessionId, String message, boolean useRag) {
        Result<String> result = (useRag ? ragAssistant : plainAssistant).chat(sessionId, message);
        return new AgentAnswer(
                sessionId,
                result.content(),
                mapToolExecutions(result.toolExecutions()),
                mapSources(result.sources()));
    }

    private List<ToolExecutionView> mapToolExecutions(List<ToolExecution> toolExecutions) {
        if (toolExecutions == null || toolExecutions.isEmpty()) {
            return List.of();
        }
        return toolExecutions.stream()
                .map(toolExecution -> new ToolExecutionView(
                        toolExecution.request().name(),
                        toolExecution.request().arguments(),
                        toolExecution.result(),
                        toolExecution.hasFailed()))
                .toList();
    }

    private List<SourceView> mapSources(List<Content> sources) {
        if (sources == null || sources.isEmpty()) {
            return List.of();
        }
        AtomicInteger counter = new AtomicInteger(1);
        return sources.stream()
                .map(content -> new SourceView(
                        resolveSource(content),
                        content.textSegment().text(),
                        counter.getAndIncrement()))
                .toList();
    }

    private String resolveSource(Content content) {
        var metadata = content.textSegment().metadata().toMap();
        Object fileName = metadata.get("file_name");
        if (fileName != null && StringUtils.hasText(fileName.toString())) {
            return fileName.toString();
        }
        Object path = metadata.get("absolute_directory_path");
        if (path != null && StringUtils.hasText(path.toString())) {
            return path.toString();
        }
        return "knowledge-base";
    }
}
