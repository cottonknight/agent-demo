package com.example.agentdemo.core;

import com.example.agentdemo.core.tool.ApiDesignTool;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ApiDesignToolTest {

    private final ApiDesignTool tool = new ApiDesignTool();

    @Test
    void shouldReturnTypicalRestRecommendations() {
        String result = tool.designApi("用户管理后台");

        Assertions.assertTrue(result.contains("POST /api/resources"));
        Assertions.assertTrue(result.contains("用户管理后台"));
    }
}
