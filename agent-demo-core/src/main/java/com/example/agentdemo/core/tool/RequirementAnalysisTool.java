package com.example.agentdemo.core.tool;

import dev.langchain4j.agent.tool.Tool;

/**
 * A deliberately deterministic tool.
 * Instead of delegating all structure generation back to the LLM, this tool outputs a stable checklist that the model
 * can further explain, making the demo easier to test and reason about.
 */
public class RequirementAnalysisTool {

    @Tool("将需求描述拆解为目标、任务、风险和验收标准")
    public String analyzeRequirement(String requirement) {
        return """
                需求分析结果
                1. 目标
                - 明确业务价值、目标用户和交付边界。

                2. 建议任务拆解
                - 梳理输入输出与关键业务规则。
                - 设计接口、状态流转和异常处理。
                - 明确数据持久化、日志、监控与测试方案。

                3. 主要风险
                - 需求边界不清导致返工。
                - 接口契约不稳定导致联调成本上升。
                - 监控与异常处理缺失导致上线风险扩大。

                4. 验收标准
                - 核心流程可跑通且有明确输入输出。
                - 关键异常场景可处理并可观测。
                - 至少具备接口测试和主要业务逻辑测试。

                原始需求：
                %s
                """.formatted(requirement);
    }
}
