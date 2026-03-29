package com.example.agentdemo.core;

import com.example.agentdemo.common.config.AgentMemoryProperties;
import com.example.agentdemo.common.dto.SessionMessageView;
import com.example.agentdemo.core.memory.SessionMemoryManager;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SessionMemoryManagerTest {

    @Test
    void shouldTrimMessagesByConfiguredWindow() {
        AgentMemoryProperties properties = new AgentMemoryProperties();
        properties.setWindow(2);
        SessionMemoryManager manager = new SessionMemoryManager(properties);

        manager.getOrCreateMemory("s1").add(new UserMessage("first"));
        manager.getOrCreateMemory("s1").add(new AiMessage("second"));
        manager.getOrCreateMemory("s1").add(new UserMessage("third"));

        List<SessionMessageView> history = manager.history("s1");
        Assertions.assertEquals(2, history.size());
        Assertions.assertEquals("AI", history.get(0).role());
        Assertions.assertEquals("third", history.get(1).content());
    }
}
