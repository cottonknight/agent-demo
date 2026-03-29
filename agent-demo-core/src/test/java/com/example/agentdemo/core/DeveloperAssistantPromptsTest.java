package com.example.agentdemo.core;

import com.example.agentdemo.core.assistant.DeveloperAssistantPrompts;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DeveloperAssistantPromptsTest {

    @Test
    void systemPromptShouldExplainToolAndRagBehavior() {
        Assertions.assertTrue(DeveloperAssistantPrompts.SYSTEM_PROMPT.contains("优先调用可用工具"));
        Assertions.assertTrue(DeveloperAssistantPrompts.SYSTEM_PROMPT.contains("知识库"));
    }
}
