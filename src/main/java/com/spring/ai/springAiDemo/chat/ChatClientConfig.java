package com.spring.ai.springAiDemo.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

  @Bean("ollamaChatClient")
     public ChatClient ollamaChatClient(OpenAiChatModel openAiChatModel) {
         return ChatClient.create(openAiChatModel);
     }

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(40).build();
    }
    @Bean("textChatClient")
    public ChatClient textChatClient(OpenAiChatModel chatModel, ChatMemory chatMemory) {

        ChatOptions options = ChatOptions.builder()
                .model("Qwen3.6-27B-Q6_K.gguf")
                .temperature(0.7)
                .maxTokens(1000)
                .build();

        return ChatClient.builder(chatModel)
                .defaultOptions(options)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    @Bean("visionChatClient")
    public ChatClient visionChatClient(OpenAiChatModel chatModel) {

        ChatOptions options = ChatOptions.builder()
                .model("Qwen3.6-27B-Q6_K.gguf")
                .temperature(0.3)
                .maxTokens(500)
                .build();

        return ChatClient.builder(chatModel)
                .defaultOptions(options)
                .build();

    }
}

