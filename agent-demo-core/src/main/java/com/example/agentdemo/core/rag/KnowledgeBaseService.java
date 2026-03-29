package com.example.agentdemo.core.rag;

import com.example.agentdemo.common.config.KnowledgeBaseProperties;
import com.example.agentdemo.common.exception.BusinessException;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import org.springframework.util.StringUtils;

/**
 * Loads local markdown files, splits them, computes embeddings and stores them in memory.
 * The implementation is intentionally explicit instead of overly abstract, because the project doubles as teaching material.
 */
public class KnowledgeBaseService {

    private final KnowledgeBaseProperties properties;
    private final EmbeddingModel embeddingModel;
    private final InMemoryEmbeddingStore<TextSegment> embeddingStore;

    private volatile KnowledgeBaseStatus status;

    public KnowledgeBaseService(KnowledgeBaseProperties properties,
                                EmbeddingModel embeddingModel,
                                InMemoryEmbeddingStore<TextSegment> embeddingStore) {
        this.properties = properties;
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.status = new KnowledgeBaseStatus(false, properties.getPath(), 0, 0);
    }

    public synchronized KnowledgeBaseStatus reload() {
        Path knowledgePath = Path.of(properties.getPath()).toAbsolutePath().normalize();
        if (!Files.exists(knowledgePath) || !Files.isDirectory(knowledgePath)) {
            throw new BusinessException("knowledge path does not exist: " + knowledgePath);
        }

        List<Document> documents;
        try (var pathStream = Files.walk(knowledgePath)) {
            documents = pathStream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".md"))
                    .sorted(Comparator.naturalOrder())
                    .map(FileSystemDocumentLoader::loadDocument)
                    .toList();
        } catch (Exception exception) {
            throw new BusinessException("failed to load knowledge files: " + exception.getMessage());
        }

        if (documents.isEmpty()) {
            throw new BusinessException("knowledge path contains no markdown files: " + knowledgePath);
        }

        List<TextSegment> segments = DocumentSplitters.recursive(
                properties.getMaxSegmentSize(),
                properties.getMaxOverlapSize()).splitAll(documents);

        if (segments.isEmpty()) {
            throw new BusinessException("knowledge base segmentation produced no segments");
        }

        Response<List<Embedding>> embeddingResponse = embeddingModel.embedAll(segments);
        embeddingStore.removeAll();
        embeddingStore.addAll(embeddingResponse.content(), segments);
        this.status = new KnowledgeBaseStatus(true, knowledgePath.toString(), documents.size(), segments.size());
        return this.status;
    }

    public KnowledgeBaseStatus currentStatus() {
        return status;
    }

    public void validateReady() {
        if (!StringUtils.hasText(properties.getPath())) {
            throw new BusinessException("knowledge path is blank");
        }
    }
}
