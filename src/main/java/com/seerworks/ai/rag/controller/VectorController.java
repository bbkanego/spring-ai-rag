package com.seerworks.ai.rag.controller;

import com.seerworks.ai.rag.dto.DocumentQueryDto;
import com.seerworks.ai.rag.service.VectorStoreService;
import org.springframework.ai.document.Document;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/vector")
@Profile("gemma")
public class VectorController {

    private final VectorStoreService vectorStoreService;

    public VectorController(VectorStoreService vectorStoreService) {
        this.vectorStoreService = vectorStoreService;
    }

    @PostMapping({ "/similarity" })
    public String getSimilarity(@RequestBody DocumentQueryDto documentQueryDto) {
        List<Document> documents = performSimilaritySearch(documentQueryDto);
        return documents.stream().limit(documentQueryDto.getTopChunksCount()).
                map(doc -> doc.getText() + ", \nMetadata: " + doc.getMetadata()).collect(Collectors.joining("\n\n---\n\n"));
    }

    @PostMapping({ "/documents" })
    public List<Document> getSimilarityDocuments(@RequestBody DocumentQueryDto documentQueryDto) {
        return performSimilaritySearch(documentQueryDto);
    }

    private List<Document> performSimilaritySearch(DocumentQueryDto documentQueryDto) {
        return this.vectorStoreService.getSimilarityResults(documentQueryDto.getQuery());
    }

    @GetMapping("/run-etl")
    public ResponseEntity<Map<String, String>> runDocumentETL() {
        this.vectorStoreService.processDocumentAsync();
        return ResponseEntity.ok(Map.of("result", "Document Processing Started"));
    }

}
