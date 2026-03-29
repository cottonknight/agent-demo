package com.example.agentdemo.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Controls short-term conversation memory.
 * This demo intentionally keeps memory in-process so learners can focus on LangChain4j concepts first.
 */
@ConfigurationProperties(prefix = "agent.memory")
public class AgentMemoryProperties {

    /**
     * Maximum number of messages retained per session.
     */
    private Integer window = 12;

    public Integer getWindow() {
        return window;
    }

    public void setWindow(Integer window) {
        this.window = window;
    }
}
