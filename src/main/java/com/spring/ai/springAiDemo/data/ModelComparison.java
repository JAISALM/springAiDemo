package com.spring.ai.springAiDemo.data;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ModelComparison {
    private final ChatClient chatClient;

    public ModelComparison(@Qualifier("textChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/compare")
    public String compareModels() {
        return chatClient.prompt()
                .user("Compare OpenAI GPT-3.5 and Ollama models")
                .call()
                .content();
    }
}
