package com.seerworks.ai.rag.controller;

import com.seerworks.ai.rag.dto.Recipe;
import com.seerworks.ai.rag.resource.EmployeeDataResource;
import io.modelcontextprotocol.client.McpSyncClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatController {
    private final ChatClient chatClient;
    private final ChatClient chatClientWithTools;
    private final EmployeeDataResource employeeDataResource;
    private static final Logger LOGGER = LoggerFactory.getLogger(ChatController.class);

    @Value("classpath:prompts/emp_db_prompt.txt")
    Resource empDbPromptResource;

    @Value("classpath:prompts/emp_db_mcp_prompt.txt")
    Resource empDbMCPPromptResource;

    // https://docs.spring.io/spring-ai/reference/api/chatclient.html#_using_an_autoconfigured_chatclient_builder
    private ChatController(ChatClient.Builder chatClientBuilder, EmployeeDataResource employeeDataResource,
                           List<McpSyncClient> mcpSyncClients) {
        this.chatClient = chatClientBuilder.build();
        LOGGER.debug("The MCP Clients are: {}", mcpSyncClients.get(0).getClientInfo());
        LOGGER.debug("The MCP Server info are: {}", mcpSyncClients.get(0).getServerInfo());
        LOGGER.debug("The MCP Server capabilities are: {}", mcpSyncClients.get(0).getServerCapabilities());
        this.chatClientWithTools = chatClientBuilder
                .defaultToolCallbacks(new SyncMcpToolCallbackProvider(mcpSyncClients))
                .build();
        LOGGER.debug("The chat model is = " + this.chatClient);
        this.employeeDataResource = employeeDataResource;
    }

    @PostMapping("/chat")
    public String chatWithMe(@RequestBody Map<String, String> query) {
        return this.chatClient.prompt()
                .user(query.get("question"))
                // this is blocking call.
                .call()
                // from the response only get the string content back
                .content();
    }

    @PostMapping("/db-chat")
    public String chatDBWithMe(@RequestBody Map<String, String> query) throws IOException {
        return this.chatClient.prompt()
                .user(
                        u -> {
                            u.text("Create a SQL Query for " +
                                    "the user question \"{userQuestion}\" based on the system prompt");
                            u.param("userQuestion", query.get("question"));
                        }
                )
                .system(empDbPromptResource.getContentAsString(StandardCharsets.UTF_8))
                // this is blocking call.
                .call()
                // from the response only get the string content back
                .content();
    }

    @PostMapping("/db-chat-tools")
    public String chatDBWithMeAndTools(@RequestBody Map<String, String> query) throws IOException {
        return this.chatClientWithTools.prompt()
                .user(
                        u -> {
                            u.text("Create a SQL Query and fetch DB results from the configured tools for " +
                                    "the user question \"{userQuestion}\" based on the system prompt");
                            u.param("userQuestion", query.get("question"));
                        }
                )
                .system(empDbMCPPromptResource.getContentAsString(StandardCharsets.UTF_8))
                // this is blocking call.
                .call()
                // from the response only get the string content back
                .content();
    }

    @PostMapping("/chat-stream")
    public Flux<String> chatStream(@RequestBody Map<String, String> query) {
        String systemPrompt = "I am a Database AI Assistant who can help with your queries related to Employee databases";
        return this.chatClient.prompt(systemPrompt)
                .user(query.get("question"))
                .stream()
                .content();
    }



    @PostMapping("/chat-response")
    public ChatResponse chatResponse(@RequestBody Map<String, String> query) {
        String systemPrompt = "I am a Database AI Assistant who can help with your queries related to Employee databases";
        return this.chatClient.prompt(systemPrompt)
                .user(query.get("question"))
                .call()
                .chatResponse();
    }

    @PostMapping("/chat-recipe")
    public Recipe chatRecipe(@RequestBody Map<String, String> query) {
        String systemPrompt = "You are a professional chef who specializes in many Indian, Chinese, Japanese, " +
                "Continental cuisines. You will provide details of a recipes when asked with detailed instructions and ingredients ";
        return this.chatClient.prompt(systemPrompt)
                .user(query.get("question"))
                .call()
                // this will allow you to create structured outputs
                .entity(Recipe.class);
    }

    @PostMapping("/employee")
    public List<Map<String, Object>> chatForSQLResults(@RequestBody Map<String, String> query) {
        if (query.isEmpty() || !query.containsKey("question")) {

        }
        return this.employeeDataResource.processQuestion(query.get("question"));
    }
}
