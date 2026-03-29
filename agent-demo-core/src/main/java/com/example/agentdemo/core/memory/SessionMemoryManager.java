package com.example.agentdemo.core.memory;

import com.example.agentdemo.common.config.AgentMemoryProperties;
import com.example.agentdemo.common.dto.SessionMessageView;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.util.StringUtils;

/**
 * Owns all in-memory conversation windows.
 * Keeping this concern in a dedicated component makes it easy to replace with Redis or database-backed memory later.
 */
public class SessionMemoryManager {

    private final AgentMemoryProperties memoryProperties;
    private final Map<String, ChatMemory> memoryMap = new ConcurrentHashMap<>();

    public SessionMemoryManager(AgentMemoryProperties memoryProperties) {
        this.memoryProperties = memoryProperties;
    }

    public ChatMemoryProvider asProvider() {
        return memoryId -> getOrCreateMemory(String.valueOf(memoryId));
    }

    public ChatMemory getOrCreateMemory(String sessionId) {
        return memoryMap.computeIfAbsent(sessionId, key -> MessageWindowChatMemory.builder()
                .id(key)
                .maxMessages(memoryProperties.getWindow())
                .build());
    }

    public List<SessionMessageView> history(String sessionId) {
        if (!StringUtils.hasText(sessionId) || !memoryMap.containsKey(sessionId)) {
            return List.of();
        }
        return memoryMap.get(sessionId).messages().stream()
                .map(this::toView)
                .collect(Collectors.toList());
    }

    private SessionMessageView toView(ChatMessage message) {
        if (message instanceof UserMessage userMessage) {
            return new SessionMessageView("USER", userMessage.singleText());
        }
        if (message instanceof AiMessage aiMessage) {
            String content = aiMessage.text();
            if (!StringUtils.hasText(content) && aiMessage.hasToolExecutionRequests()) {
                content = "AI requested tool execution";
            }
            return new SessionMessageView("AI", content);
        }
        if (message instanceof SystemMessage systemMessage) {
            return new SessionMessageView("SYSTEM", systemMessage.text());
        }
        if (message instanceof ToolExecutionResultMessage toolMessage) {
            return new SessionMessageView("TOOL_RESULT", toolMessage.text());
        }
        return new SessionMessageView(message.type().name(), message.toString());
    }
}
