package com.seerworks.ai.rag.component;

import com.seerworks.ai.rag.service.ChatHelperService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service("smartContractPdfChunker")
public class SmartContractPdfChunker implements SmartChunker {

    public static final Logger LOGGER = LoggerFactory.getLogger(SmartContractPdfChunker.class);
    private final TokenTextSplitter tokenTextSplitter = new TokenTextSplitter(800,
            200, 5, 10000, true);
    private final ChatHelperService chatHelperService;
    private final NomicPrefixTransformer nomicPrefixTransformer;

    public SmartContractPdfChunker(ChatHelperService chatHelperService, NomicPrefixTransformer nomicPrefixTransformer) {
        this.chatHelperService = chatHelperService;
        this.nomicPrefixTransformer = nomicPrefixTransformer;
    }

    public List<Document> performSmartChunking(Resource resource) {
        PagePdfDocumentReader reader = new PagePdfDocumentReader(resource);
        List<Document> pages = reader.read();  // one Document per page (Tika does this by default)

        List<Document> smartChunks = new ArrayList<>();
        LOGGER.debug("--->>> The number of Documents created = {}", pages.size());

        for (Document page : pages) {
            String text = page.getText();
            LOGGER.debug("\n-------------------------------\n");
            LOGGER.debug("The page content is {}", text);
            LOGGER.debug("\n-------------------------------\n");
            // Extract section title using simple but very effective regex patterns
            String sectionTitle = extractSectionTitle(text);
            //String summary = extractSectionSummary(text);
            String pageNumber = page.getMetadata().getOrDefault("page_number", "unknown").toString();
            String sourceFile = resource.getFilename();

            // Split the page into logical sections first (before token splitting)
            List<String> sections = splitPageIntoSections(text);

            for (String section : sections) {
                if (section.trim().length() < 100) continue; // skip headers/footers

                Document doc = new Document(section);
                String detectedTitle = cleanTitle(sectionTitle);
                doc.getMetadata().put("source_file", sourceFile);
                doc.getMetadata().put("page", pageNumber);
                doc.getMetadata().put("section_title", detectedTitle);
                doc.getMetadata().put("document_type", detectedTitle);
                //doc.getMetadata().put("summary", summary);

                // Now do normal token splitting on each logical section
                List<Document> tokenChunks = tokenTextSplitter.apply(List.of(doc));
                tokenChunks = nomicPrefixTransformer.apply(tokenChunks);

                // Enrich every token chunk with the section title
                tokenChunks.forEach(chunk -> {
                    chunk.getMetadata().putAll(doc.getMetadata());
                    // This is the magic line that will save you:
                    chunk.getMetadata().put("keywords", extractKeywords(chunk.getText(), 20));
                    //chunk.getMetadata().put("summary", extractSectionSummary(chunk.getText()));
                });

                smartChunks.addAll(tokenChunks);
            }
        }
        LOGGER.debug("Added " + smartChunks.size() + " smart chunks with section metadata");
        return smartChunks;
    }

    private String buildKeywords(String text, String sectionTitle) {
        Set<String> tags = new HashSet<>();

        // 1. Use section title (huge signal)
        if (sectionTitle != null) {
            String lower = sectionTitle.toLowerCase();
            if (lower.contains("recall") || lower.contains("withdrawal")) tags.add("product recall");
            if (lower.contains("exhibit c")) tags.add("kroger recall billing");
            if (lower.contains("rope")) tags.add("RoPE positional embeddings");
            if (lower.contains("scaling laws")) tags.add("scaling laws compute optimal");
            if (lower.contains("pre-training")) tags.add("pretraining data");
        }

        // 2. Hard-coded high-value patterns
        String lowerText = text.toLowerCase();
        if (lowerText.contains("product recall") || lowerText.contains("quick recall"))
            tags.add("product recall");
        if (lowerText.contains("rope") && lowerText.contains("500,000"))
            tags.add("RoPE theta 500000 long context");
        if (lowerText.contains("exhibit c"))
            tags.add("recall costs vendor billing");
        if (lowerText.contains("scaling laws"))
            tags.add("chinchilla scaling laws");

        // 3. Add generic ones
        tags.add("kroger");
        tags.add("vendor agreement");

        return String.join(", ", tags);
    }

    private String extractSectionTitle(String text) {
        return this.chatHelperService.generateTitle(text);
    }

    private String extractSectionSummary(String text) {
        return this.chatHelperService.generateSummary(text);
    }

    private String cleanTitle(String title) {
        return !StringUtils.isBlank(title)? title.replaceAll("[\r\n]+", " ").trim(): "no_title";
    }

    private List<String> splitPageIntoSections(String pageText) {
        // Split on known section patterns – this keeps Exhibit C intact!
        return Arrays.stream(pageText.split("(?=^(Exhibit [A-Z]|\\d+\\.?\\d*\\s+[A-Z]|\nTable \\d))", Pattern.MULTILINE))
                .filter(s -> s.trim().length() > 50)
                .collect(Collectors.toList());
    }
}
