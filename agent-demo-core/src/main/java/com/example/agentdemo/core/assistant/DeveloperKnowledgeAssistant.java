package com.example.agentdemo.core.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * AI Service is the highest-level abstraction in this demo.
 * Calling code only sees a Java interface, while LangChain4j handles prompt rendering, memory, tools and RAG behind it.
 */
public interface DeveloperKnowledgeAssistant {

    @SystemMessage(DeveloperAssistantPrompts.SYSTEM_PROMPT)
    @UserMessage("""
            用户问题如下：
            {{message}}
            """)
    Result<String> chat(@MemoryId String sessionId, @V("message") String message);
}
