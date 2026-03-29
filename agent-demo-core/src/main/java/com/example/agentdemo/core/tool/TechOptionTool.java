package com.example.agentdemo.core.tool;

import dev.langchain4j.agent.tool.Tool;

/**
 * Produces a repeatable comparison frame that the model can present to the user.
 */
public class TechOptionTool {

    @Tool("对多个技术方案做对比并输出推荐角度")
    public String compareTechOptions(String optionsDescription) {
        return """
                技术选型对比框架
                1. 评估维度
                - 学习成本
                - 交付效率
                - 扩展性
                - 运维复杂度
                - 团队匹配度

                2. 推荐输出方式
                - 先列候选方案。
                - 对每个方案说明优点、缺点、适用场景。
                - 最后给出推荐方案和落地步骤。

                3. Java后端常见判断原则
                - 如果追求快速上线，优先低运维复杂度方案。
                - 如果追求长期扩展，优先接口清晰、边界明确、替换成本低的方案。
                - 如果团队经验有限，优先成熟生态而不是新奇方案。

                待比较内容：
                %s
                """.formatted(optionsDescription);
    }
}
