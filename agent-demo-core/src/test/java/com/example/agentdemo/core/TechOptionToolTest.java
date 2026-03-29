package com.example.agentdemo.core;

import com.example.agentdemo.core.tool.TechOptionTool;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TechOptionToolTest {

    private final TechOptionTool tool = new TechOptionTool();

    @Test
    void shouldOutputComparisonDimensions() {
        String result = tool.compareTechOptions("Redis 和 Caffeine 的缓存方案对比");

        Assertions.assertTrue(result.contains("学习成本"));
        Assertions.assertTrue(result.contains("Redis"));
    }
}
