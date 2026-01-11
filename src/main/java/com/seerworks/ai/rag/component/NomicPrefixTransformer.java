package com.seerworks.ai.rag.component;

import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class NomicPrefixTransformer implements DocumentTransformer {
    private static final String DOCUMENT_PREFIX = "search_document: ";

    @Override
    public List<Document> apply(List<Document> documents) {
        return documents.stream()
                .map(doc -> {
                    String prefixedContent = DOCUMENT_PREFIX + doc.getText();
                    // Create a new Document with prefixed content, preserving metadata and id
                    return new Document(doc.getId(), prefixedContent, doc.getMetadata());
                })
                .collect(Collectors.toList());
    }
}
