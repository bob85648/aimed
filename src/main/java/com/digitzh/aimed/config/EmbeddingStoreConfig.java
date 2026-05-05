package com.digitzh.aimed.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeEmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeServerlessIndexConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmbeddingStoreConfig {

    @Autowired
    private EmbeddingModel embeddingModel;

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        // 创建 Pinecone 向量存储
        EmbeddingStore<TextSegment> embeddingStore = PineconeEmbeddingStore.builder()
                .apiKey("pcsk_79tu1y_ASGSfUbsACTd6oAKHTM2xLXWKHsjJvQHyxNk9miP7J9ZYzqvEyxFqGXxJ8uTX65") // 直接写死 API Key（仅测试用）
                .index("aimed-index") // 如果指定的索引不存在，将创建一个新的索引
                .nameSpace("aimed-namespace") // 如果指定的命名空间不存在，将创建一个新的命名空间
                .createIndex(PineconeServerlessIndexConfig.builder()
                        .cloud("AWS") // 指定索引部署在 AWS 云服务上
                        .region("us-east-1") // 指定索引所在的 AWS 区域
                        .dimension(embeddingModel.dimension()) // 向量维度必须和 embeddingModel 一致
                        .build())
                .build();

        return embeddingStore;
    }
}
