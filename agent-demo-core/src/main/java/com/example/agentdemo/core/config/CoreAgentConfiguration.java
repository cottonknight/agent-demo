package com.example.agentdemo.core.config;

import com.example.agentdemo.common.config.AgentAiProperties;
import com.example.agentdemo.common.config.AgentMemoryProperties;
import com.example.agentdemo.common.config.KnowledgeBaseProperties;
import com.example.agentdemo.core.assistant.DeveloperKnowledgeAssistant;
import com.example.agentdemo.core.memory.SessionMemoryManager;
import com.example.agentdemo.core.rag.KnowledgeBaseService;
import com.example.agentdemo.core.service.AgentCapabilityService;
import com.example.agentdemo.core.service.DeveloperAssistantGateway;
import com.example.agentdemo.core.service.LangChain4jDeveloperAssistantGateway;
import com.example.agentdemo.core.tool.ApiDesignTool;
import com.example.agentdemo.core.tool.RequirementAnalysisTool;
import com.example.agentdemo.core.tool.TechOptionTool;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * Explicit Spring configuration is used instead of magic autoconfiguration so learners can see exactly how the agent is
 * assembled from model, tools, memory and retrieval pieces.
 */
@Configuration
public class CoreAgentConfiguration {

    @Bean
    public RequirementAnalysisTool requirementAnalysisTool() {
        return new RequirementAnalysisTool();
    }

    @Bean
    public ApiDesignTool apiDesignTool() {
        return new ApiDesignTool();
    }

    @Bean
    public TechOptionTool techOptionTool() {
        return new TechOptionTool();
    }

    @Bean
    public SessionMemoryManager sessionMemoryManager(AgentMemoryProperties memoryProperties) {
        return new SessionMemoryManager(memoryProperties);
    }

    @Bean
    public ChatModel chatModel(AgentAiProperties aiProperties) {
        validateAiConfiguration(aiProperties);
        return OpenAiChatModel.builder()
                .baseUrl(aiProperties.getBaseUrl())
                .apiKey(aiProperties.getApiKey())
                .modelName(aiProperties.getChatModel())
                .temperature(aiProperties.getTemperature())
                .maxTokens(aiProperties.getMaxTokens())
                .timeout(Duration.ofSeconds(90))
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel(AgentAiProperties aiProperties) {
        validateAiConfiguration(aiProperties);
        if (!StringUtils.hasText(aiProperties.getEmbeddingModel())) {
            throw new IllegalStateException("agent.ai.embedding-model must be configured for RAG");
        }
        return OpenAiEmbeddingModel.builder()
                .baseUrl(aiProperties.getBaseUrl())
                .apiKey(aiProperties.getApiKey())
                .modelName(aiProperties.getEmbeddingModel())
                .timeout(Duration.ofSeconds(90))
                .build();
    }

    @Bean
    public InMemoryEmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    @Bean
    public KnowledgeBaseService knowledgeBaseService(KnowledgeBaseProperties properties,
                                                     EmbeddingModel embeddingModel,
                                                     InMemoryEmbeddingStore<TextSegment> embeddingStore) {
        KnowledgeBaseService knowledgeBaseService = new KnowledgeBaseService(properties, embeddingModel, embeddingStore);
        knowledgeBaseService.validateReady();
        knowledgeBaseService.reload();
        return knowledgeBaseService;
    }

    @Bean
    public ContentRetriever contentRetriever(KnowledgeBaseProperties properties,
                                             EmbeddingModel embeddingModel,
                                             InMemoryEmbeddingStore<TextSegment> embeddingStore) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(properties.getMaxResults())
                .minScore(properties.getMinScore())
                .build();
    }

    @Bean
    public RetrievalAugmentor retrievalAugmentor(ContentRetriever contentRetriever) {
        return DefaultRetrievalAugmentor.builder()
                .contentRetriever(contentRetriever)
                .build();
    }

    @Bean("plainDeveloperAssistant")
    public DeveloperKnowledgeAssistant plainDeveloperAssistant(ChatModel chatModel,
                                                               SessionMemoryManager memoryManager,
                                                               RequirementAnalysisTool requirementAnalysisTool,
                                                               ApiDesignTool apiDesignTool,
                                                               TechOptionTool techOptionTool) {
        return AiServices.builder(DeveloperKnowledgeAssistant.class)
                .chatModel(chatModel)
                .chatMemoryProvider(memoryManager.asProvider())
                .tools(requirementAnalysisTool, apiDesignTool, techOptionTool)
                .build();
    }

    @Bean("ragDeveloperAssistant")
    public DeveloperKnowledgeAssistant ragDeveloperAssistant(ChatModel chatModel,
                                                             SessionMemoryManager memoryManager,
                                                             RetrievalAugmentor retrievalAugmentor,
                                                             RequirementAnalysisTool requirementAnalysisTool,
                                                             ApiDesignTool apiDesignTool,
                                                             TechOptionTool techOptionTool) {
        return AiServices.builder(DeveloperKnowledgeAssistant.class)
                .chatModel(chatModel)
                .chatMemoryProvider(memoryManager.asProvider())
                .retrievalAugmentor(retrievalAugmentor)
                .tools(requirementAnalysisTool, apiDesignTool, techOptionTool)
                .build();
    }

    @Bean
    public DeveloperAssistantGateway developerAssistantGateway(
            @Qualifier("ragDeveloperAssistant") DeveloperKnowledgeAssistant ragDeveloperAssistant,
            @Qualifier("plainDeveloperAssistant") DeveloperKnowledgeAssistant plainDeveloperAssistant) {
        return new LangChain4jDeveloperAssistantGateway(ragDeveloperAssistant, plainDeveloperAssistant);
    }

    @Bean
    public AgentCapabilityService agentCapabilityService(AgentAiProperties aiProperties,
                                                         KnowledgeBaseService knowledgeBaseService) {
        return new AgentCapabilityService(aiProperties, knowledgeBaseService);
    }

    private void validateAiConfiguration(AgentAiProperties aiProperties) {
        if (!StringUtils.hasText(aiProperties.getBaseUrl())) {
            throw new IllegalStateException("agent.ai.base-url must be configured");
        }
        if (!StringUtils.hasText(aiProperties.getApiKey())) {
            throw new IllegalStateException("agent.ai.api-key must be configured");
        }
        if (!StringUtils.hasText(aiProperties.getChatModel())) {
            throw new IllegalStateException("agent.ai.chat-model must be configured");
        }
    }
}
