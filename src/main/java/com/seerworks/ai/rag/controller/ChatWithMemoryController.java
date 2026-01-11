package com.seerworks.ai.rag.controller;

import com.seerworks.ai.rag.service.ChatHelperService;
import com.seerworks.ai.rag.service.VectorStoreService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chatbot/memory")
public class ChatWithMemoryController {
    private final ChatClient chatClient;
    private final VectorStoreService vectorStoreService;
    private final ChatHelperService chatHelperService;

    public ChatWithMemoryController(ChatClient.Builder builder, ChatMemory chatMemory, ChatHelperService chatHelperService,
                                    VectorStoreService vectorStoreService) {
        this.vectorStoreService = vectorStoreService;
        this.chatClient = builder.
                defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory)
                        .build()).build();
        this.chatHelperService = chatHelperService;
    }

    @PostMapping("/chat")
    public String chatWithMe(@RequestBody Map<String, String> query) {
        return this.chatClient.prompt().user(query.get("question")).call().content();
    }

    @PostMapping("/contract-bot")
    public String llamaChat(@RequestBody Map<String, String> query) {
        List<Document> documents = this.vectorStoreService.getSimilarityResults(query.get("question"));
        String context = documents.stream().limit(5).
                map(Document::getText).collect(Collectors.joining("\n\n---\n\n"));
        String prompt = """
                Answer the question using ONLY the following context from the Vendor contract information.
                Do not make up answers. Refer the correct sections and make sure that your answer is as accurate as possible.
                In you answer site all the sections you used to come up with your answer as citations section.
                If the answer is not in the context, say "I don't know".
            
                Context:
                %s
            
                Question: %s
                Answer:
                """.formatted(context, query.get("question"));
        return this.chatClient.prompt(prompt)
                //.system(context)
                // this is blocking call.
                .call()
                // from the response only get the string content back
                .content();
    }

    @PostMapping("/title-bot")
    public String titleBot(@RequestBody Map<String, String> query) {
        String context = query.get("context");
        return this.chatHelperService.generateTitle(context);
    }

    @PostMapping("/summary-bot")
    public String summaryBot(@RequestBody Map<String, String> query) {
        String context = query.get("context");
        return this.chatHelperService.generateSummary(context);
    }

}
