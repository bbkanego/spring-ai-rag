package com.seerworks.ai.rag.service;

import com.seerworks.ai.rag.component.SmartChunker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

/**
 * https://docs.spring.io/spring-ai/reference/api/vectordbs/pgvector.html
 */
@Service
@Profile("gemma")
public class VectorStoreService extends BaseService {

    private final SmartChunker smartContractPdfChunker;
    private final VectorStore vectorStore;

    public static final Logger LOGGER = LoggerFactory.getLogger(VectorStoreService.class);

    public VectorStoreService(@Qualifier("seerWorksVectorStore") VectorStore vectorStore,
                              SmartChunker smartContractPdfChunker, VectorStore vectorStore1) {
        this.smartContractPdfChunker = smartContractPdfChunker;
        this.vectorStore = vectorStore1;
    }

    private Resource[] readDocumentsFromDir(String directoryPath) {
        // 1. Resolve all files in the directory (supports ** for recursive)
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        try {
            return resolver.getResources("classpath:"+ directoryPath + "/*.*");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Document> getSimilarityResults(String query) {
        // Retrieve documents similar to a query
        return this.vectorStore
                .similaritySearch(SearchRequest.builder()
                        .query("search_query: " + query).topK(10)
                        //.similarityThreshold(0.70)
                        .build());
    }

    @Async
    public void processDocumentAsync() {
        Resource[] resources = readDocumentsFromDir("documents");
        for (Resource resource: resources) {
            try {
                List<Document> smartChunks = smartContractPdfChunker.performSmartChunking(resource);
                this.vectorStore.add(smartChunks);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
