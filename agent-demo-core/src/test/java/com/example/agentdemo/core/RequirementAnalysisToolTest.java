package com.example.agentdemo.core;

import com.example.agentdemo.core.tool.RequirementAnalysisTool;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RequirementAnalysisToolTest {

    private final RequirementAnalysisTool tool = new RequirementAnalysisTool();

    @Test
    void shouldIncludeCoreRequirementSections() {
        String result = tool.analyzeRequirement("做一个订单查询接口");

        Assertions.assertTrue(result.contains("目标"));
        Assertions.assertTrue(result.contains("主要风险"));
        Assertions.assertTrue(result.contains("订单查询接口"));
    }
}
