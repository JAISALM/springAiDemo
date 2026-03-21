package com.spring.ai.springAiDemo.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChatClientConfig {


   //no need of bean now since we have only one chat client
   @Bean("ollamaChatClient")
    public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel) {
        return ChatClient.create(ollamaChatModel);
    }

    @Bean("openaiChatClient")
    public ChatClient openaiChatClient(OpenAiChatModel openAiChatModel) {
        return ChatClient.create(openAiChatModel);
    }

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(40).build();
    }
// we need to create ChatOptions object to map separate model of same ChatModel
    @Bean("textChatClient")
    public ChatClient textChatClient(OllamaChatModel chatModel, ChatMemory chatMemory) {

        ChatOptions options = ChatOptions.builder()
                //.model("qwen2.5-coder:32b")
                .model("llama3.2:latest")
                .temperature(0.7)
                .maxTokens(1000)
                .build();

        return ChatClient.builder(chatModel)
                .defaultOptions(options)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    @Bean("visionChatClient")
    public ChatClient visionChatClient(OllamaChatModel chatModel) {

        ChatOptions options = ChatOptions.builder()
                .model("bakllava:latest")
                .temperature(0.3)
                .maxTokens(500)
                .build();

        return ChatClient.builder(chatModel)
                .defaultOptions(options)
                .build();

    }
}


