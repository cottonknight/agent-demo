package com.example.agentdemo.core;

import com.example.agentdemo.common.config.KnowledgeBaseProperties;
import com.example.agentdemo.core.rag.KnowledgeBaseService;
import com.example.agentdemo.core.rag.KnowledgeBaseStatus;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KnowledgeBaseServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldReloadMarkdownKnowledgeIntoEmbeddingStore() throws IOException {
        Files.writeString(tempDir.resolve("java-style.md"), """
                # Java Code Style

                服务层需要做参数校验、日志记录和异常归类。
                """);

        KnowledgeBaseProperties properties = new KnowledgeBaseProperties();
        properties.setPath(tempDir.toString());
        InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();
        KnowledgeBaseService service = new KnowledgeBaseService(properties, new FakeEmbeddingModel(), store);

        KnowledgeBaseStatus status = service.reload();

        Assertions.assertTrue(status.enabled());
        Assertions.assertEquals(1, status.documentCount());
        Assertions.assertTrue(status.segmentCount() > 0);
        Assertions.assertFalse(store.search(EmbeddingSearchRequest.builder()
                .queryEmbedding(Embedding.from(new float[]{1.0F, 1.0F, 1.0F}))
                .maxResults(3)
                .minScore(0.0)
                .build()).matches().isEmpty());
    }

    private static class FakeEmbeddingModel implements EmbeddingModel {

        @Override
        public Response<List<Embedding>> embedAll(List<TextSegment> textSegments) {
            List<Embedding> embeddings = textSegments.stream()
                    .map(segment -> {
                        float length = segment.text().length();
                        float whitespace = (float) segment.text().chars().filter(Character::isWhitespace).count();
                        float hash = Math.abs(segment.text().hashCode() % 1_000) / 1_000.0F;
                        return Embedding.from(new float[]{length, whitespace, hash});
                    })
                    .toList();
            return Response.from(embeddings);
        }
    }
}
