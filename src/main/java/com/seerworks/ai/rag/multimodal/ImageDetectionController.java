package com.seerworks.ai.rag.multimodal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/multimodal")
public class ImageDetectionController {
    private final ChatClient chatClient;
    private final Logger LOGGER = LoggerFactory.getLogger(ImageDetectionController.class);

    @Value("classpath:images/sample-birch.jpg")
    Resource imageToReview;

    public ImageDetectionController(ChatClient.Builder chatClient) {
        LOGGER.debug("****************ImageDetectionController bean created *********");
        this.chatClient = chatClient.build();
    }

    @RequestMapping("/image-to-text")
    public String analyzeImage() throws IOException {
        LOGGER.debug("The file details are: {}", imageToReview.getFile().getTotalSpace());
        Media media = new Media(MimeTypeUtils.IMAGE_JPEG, imageToReview);
        UserMessage userMessage = UserMessage.builder()
                .text("Extract text from this image.")
                .media(media)
                .build();
        Prompt prompt = new Prompt(userMessage);
        return chatClient.prompt(prompt).call().content();
    }
}
