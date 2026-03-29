package com.example.agentdemo.api;

import com.example.agentdemo.api.config.GlobalExceptionHandler;
import com.example.agentdemo.api.controller.CapabilityController;
import com.example.agentdemo.api.controller.ChatController;
import com.example.agentdemo.api.controller.KnowledgeController;
import com.example.agentdemo.api.controller.SessionController;
import com.example.agentdemo.api.service.AgentApplicationService;
import com.example.agentdemo.common.dto.CapabilityResponse;
import com.example.agentdemo.common.dto.ChatResponse;
import com.example.agentdemo.common.dto.KnowledgeReloadResponse;
import com.example.agentdemo.common.dto.ModelConfigSummary;
import com.example.agentdemo.common.dto.SessionHistoryResponse;
import com.example.agentdemo.common.dto.SessionMessageView;
import com.example.agentdemo.common.dto.SourceView;
import com.example.agentdemo.common.dto.ToolExecutionView;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Offline endpoint tests.
 * They verify request mapping, validation and response shape without needing a real model provider.
 */
@WebMvcTest(controllers = {
        ChatController.class,
        SessionController.class,
        KnowledgeController.class,
        CapabilityController.class
})
@Import(GlobalExceptionHandler.class)
class AgentApiWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AgentApplicationService agentApplicationService;

    @Test
    void shouldHandleChatRequest() throws Exception {
        Mockito.when(agentApplicationService.chat(Mockito.any())).thenReturn(new ChatResponse(
                "session-1",
                "这是一个示例回答",
                List.of(new ToolExecutionView("RequirementAnalysisTool", "{\"requirement\":\"demo\"}", "ok", false)),
                List.of(new SourceView("coding-guidelines.md", "服务层需要校验参数。", 1))));

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "帮我拆一下需求",
                                  "sessionId": "session-1",
                                  "useRag": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.sessionId").value("session-1"))
                .andExpect(jsonPath("$.data.toolCalls[0].name").value("RequirementAnalysisTool"))
                .andExpect(jsonPath("$.data.sources[0].source").value("coding-guidelines.md"));
    }

    @Test
    void shouldValidateBlankChatMessage() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturnSessionHistory() throws Exception {
        Mockito.when(agentApplicationService.history("session-2")).thenReturn(new SessionHistoryResponse(
                "session-2",
                List.of(
                        new SessionMessageView("USER", "你好"),
                        new SessionMessageView("AI", "你好，我可以帮你分析需求。"))));

        mockMvc.perform(get("/api/sessions/session-2/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.messages[0].role").value("USER"))
                .andExpect(jsonPath("$.data.messages[1].content").value("你好，我可以帮你分析需求。"));
    }

    @Test
    void shouldReloadKnowledge() throws Exception {
        Mockito.when(agentApplicationService.reloadKnowledge()).thenReturn(
                new KnowledgeReloadResponse("knowledge base reloaded", "knowledge", 3, 12));

        mockMvc.perform(post("/api/knowledge/reload"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.documentCount").value(3))
                .andExpect(jsonPath("$.data.segmentCount").value(12));
    }

    @Test
    void shouldReturnCapabilities() throws Exception {
        Mockito.when(agentApplicationService.capabilities()).thenReturn(new CapabilityResponse(
                List.of("RequirementAnalysisTool", "ApiDesignTool", "TechOptionTool"),
                new ModelConfigSummary("https://api.openai.com/v1", "gpt-4o-mini", "text-embedding-3-small"),
                true,
                "knowledge",
                3,
                12));

        mockMvc.perform(get("/api/agent/capabilities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tools[0]").value("RequirementAnalysisTool"))
                .andExpect(jsonPath("$.data.ragEnabled").value(true));
    }
}
