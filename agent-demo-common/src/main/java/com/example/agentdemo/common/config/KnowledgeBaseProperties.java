package com.example.agentdemo.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Describes the lightweight local knowledge base used for RAG.
 */
@ConfigurationProperties(prefix = "agent.knowledge")
public class KnowledgeBaseProperties {

    /**
     * Directory containing markdown files used as the local knowledge corpus.
     */
    private String path = "knowledge";

    /**
     * Number of retrieval hits passed into the prompt.
     */
    private Integer maxResults = 3;

    /**
     * Minimum similarity score accepted from the embedding store.
     */
    private Double minScore = 0.6D;

    /**
     * Splitter segment size. Characters are sufficient for a learning project and keep setup simple.
     */
    private Integer maxSegmentSize = 500;

    /**
     * Overlap keeps neighboring context so answers can reference continuous paragraphs.
     */
    private Integer maxOverlapSize = 80;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Integer getMaxResults() {
        return maxResults;
    }

    public void setMaxResults(Integer maxResults) {
        this.maxResults = maxResults;
    }

    public Double getMinScore() {
        return minScore;
    }

    public void setMinScore(Double minScore) {
        this.minScore = minScore;
    }

    public Integer getMaxSegmentSize() {
        return maxSegmentSize;
    }

    public void setMaxSegmentSize(Integer maxSegmentSize) {
        this.maxSegmentSize = maxSegmentSize;
    }

    public Integer getMaxOverlapSize() {
        return maxOverlapSize;
    }

    public void setMaxOverlapSize(Integer maxOverlapSize) {
        this.maxOverlapSize = maxOverlapSize;
    }
}
