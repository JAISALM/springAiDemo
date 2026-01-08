package com.spring.ai.springAiDemo.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChatClientConfig {


   /*
   no need of bean now since we have only one chat client
   @Bean
    public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel) {
        return ChatClient.create(ollamaChatModel);
    }*/

    /*@Bean - we need to add dependency for this one
    public ChatClient openaiChatClient(OpenAiChatModel openAiChatModel) {
        return ChatClient.create(openAiChatModel);
    }*/
// we need to create ChatOptions object to map separate model of same ChatModel
    @Bean("textChatClient")
    public ChatClient textChatClient(OllamaChatModel chatModel) {

        ChatOptions options = ChatOptions.builder()
                .model("qwen2.5-coder:32b")
                .temperature(0.7)
                .maxTokens(1000)
                .build();

        return ChatClient.builder(chatModel)
                .defaultOptions(options)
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


