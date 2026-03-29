package com.example.agentdemo.core.tool;

import dev.langchain4j.agent.tool.Tool;

/**
 * Helps learners connect LLM能力 with the familiar REST API design workflow.
 */
public class ApiDesignTool {

    @Tool("根据业务场景给出REST API设计建议")
    public String designApi(String businessScenario) {
        return """
                REST API设计建议
                1. 资源建模
                - 先确定核心资源、子资源和查询条件。

                2. 建议接口
                - POST /api/resources
                - GET /api/resources/{id}
                - GET /api/resources
                - PUT /api/resources/{id}
                - DELETE /api/resources/{id}

                3. 设计检查项
                - 请求参数是否有校验与幂等约束。
                - 响应结构是否统一，错误码是否清晰。
                - 是否补充分页、排序、审计字段和权限边界。

                4. 建议补充
                - 输出DTO、状态枚举、异常码、接口测试示例。

                场景说明：
                %s
                """.formatted(businessScenario);
    }
}
