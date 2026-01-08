package com.spring.ai.springAiDemo.multimodel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ImageDetection {
    private final ChatClient chatClient;
    @Value("classpath:images/full-hd-kerala-background.jpg")
    Resource imageResource;

    public ImageDetection(@Qualifier("visionChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/image-to-text")
    public String detectImage() {
        return chatClient.prompt()
                .user(u -> {
                    u.text("describe what you see in the following image ?");
                    u.media(MimeTypeUtils.IMAGE_JPEG, imageResource);
                })
                //.system("You are an image object detector.")
                .call()
                .content();
    }
}
