package com.seerworks.ai.rag.configuration;

import org.springframework.context.annotation.Configuration;

@Configuration
public class MultipleChatModelConfiguration {

    /**
     * The below demos how you can turn off the auto-configuration of the models and then build
     * your own ChatClient. For this to work you will need to set:
     * spring.ai.chat.client.enabled=false
     * The above will turn off the auto config.
     * Once the below bean is created, then you can inject this as a ChatClient with the
     * @Qualifier annotation wherever you need it.
     * @param ollamaChatModel
     * @return
     */
//    @Bean("ollamaChatModel")
//    public ChatClient ollamaChatModel(OllamaChatModel ollamaChatModel) {
//        return ChatClient.create(ollamaChatModel);
//    }
}
