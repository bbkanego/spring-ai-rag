package com.seerworks.ai.rag.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatHelperService extends BaseService {
    private final ChatClient chatClient;

    public ChatHelperService(ChatClient.Builder chatClient) {
        this.chatClient = chatClient.build();
    }

    public String generateTitle(String context) {
        String prompt = """
                Context:
                %s
            
                Question: For the above text/context come up with a cogent and succinct title/heading.
                ONLY come up with 1 BEST title/Heading.
                Answer:
                """.formatted(context);
        return this.chatClient.prompt(prompt)
                //.system(context)
                // this is blocking call.
                .call()
                // from the response only get the string content back
                .content();
    }

    public String generateSummary(String context) {
        String prompt = """
                Context:
                %s
            
                Question: For the above text/context come up with a cogent and succinct summary.
                Do not be verbose. But make sure that summary catches all the salient points of the source text.
                Answer:
                """.formatted(context);
        return this.chatClient.prompt(prompt)
                //.system(context)
                // this is blocking call.
                .call()
                // from the response only get the string content back
                .content();
    }
}
