package com.spring.ai.springAiDemo.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/config")
public class ConfigurationController {

    private final ChatClient ollamaChatClient;
    private final ChatClient textChatClient;
    private final ChatClient visionChatClient;
    private final ChatModel chatModel;

    public ConfigurationController(
            @Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
            @Qualifier("textChatClient") ChatClient textChatClient,
            @Qualifier("visionChatClient") ChatClient visionChatClient,
            ChatModel chatModel) {
        this.ollamaChatClient = ollamaChatClient;
        this.textChatClient = textChatClient;
        this.visionChatClient = visionChatClient;
        this.chatModel = chatModel;
    }

    @GetMapping("/list")
    public Map<String, String> listConfigurations() {
        log.info("Listing configurations");
        Map<String, String> config = new HashMap<>();
        config.put("ollama_chat_client", "ollamaChatClient");
        config.put("text_chat_client", "textChatClient");
        config.put("vision_chat_client", "visionChatClient");
        config.put("chat_model", chatModel.getClass().getSimpleName());
        return config;
    }

    @GetMapping("/chat/options")
    public Map<String, Object> getChatOptions(@RequestParam String clientName) {
        log.info("Getting chat options for client: {}", clientName);
        Map<String, Object> options = new HashMap<>();

        switch (clientName.toLowerCase()) {
            case "text":
                options.put("client", "textChatClient");
                options.put("model", "Qwen3.6-27B-Q8_0.gguf");
                options.put("temperature", 0.7);
                options.put("maxTokens", 1000);
                break;
            case "vision":
                options.put("client", "visionChatClient");
                options.put("model", "Qwen3.6-27B-Q8_0.gguf");
                options.put("temperature", 0.3);
                options.put("maxTokens", 500);
                break;
            case "ollama":
                options.put("client", "ollamaChatClient");
                options.put("model", "default");
                options.put("temperature", 1.0);
                options.put("maxTokens", null);
                break;
            default:
                options.put("error", "Unknown client name");
        }

        return options;
    }

    @PostMapping("/chat/options/update")
    public Map<String, Object> updateChatOptions(
            @RequestParam String clientName,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Double temperature,
            @RequestParam(required = false) Integer maxTokens) {

        log.info("Updating chat options for client: {}", clientName);
        Map<String, Object> result = new HashMap<>();
        result.put("client", clientName);

        if (model != null) {
            result.put("model", model);
        }
        if (temperature != null) {
            result.put("temperature", temperature);
        }
        if (maxTokens != null) {
            result.put("maxTokens", maxTokens);
        }

        result.put("message", "Configuration updated for " + clientName);
        return result;
    }

    @GetMapping("/chat/model")
    public Map<String, Object> getChatModel(@RequestParam String modelName) {
        log.info("Getting chat model info for: {}", modelName);
        Map<String, Object> modelInfo = new HashMap<>();

        switch (modelName.toLowerCase()) {
            case "ollama":
                modelInfo.put("name", "chatModel");
                modelInfo.put("type", chatModel.getClass().getSimpleName());
                modelInfo.put("provider", "local");
                modelInfo.put("apiUrl", "http://localhost:8100");
                break;
            default:
                modelInfo.put("error", "Unknown model name");
        }

        return modelInfo;
    }

    @PostMapping("/chat/model/update")
    public Map<String, Object> updateChatModel(
            @RequestParam String modelName,
            @RequestParam(required = false) String apiUrl,
            @RequestParam(required = false) String apiKey) {

        log.info("Updating chat model for: {}", modelName);
        Map<String, Object> result = new HashMap<>();
        result.put("model", modelName);

        if (apiUrl != null) {
            result.put("apiUrl", apiUrl);
        }
        if (apiKey != null) {
            result.put("apiKey", "***REDACTED***");
        }

        result.put("message", "Model configuration updated for " + modelName);
        return result;
    }

    @GetMapping("/memory")
    public Map<String, Object> getMemoryConfig() {
        log.info("Getting memory configuration");
        Map<String, Object> memoryConfig = new HashMap<>();
        memoryConfig.put("type", "MessageWindowChatMemory");
        memoryConfig.put("repository", "InMemoryChatMemoryRepository");
        memoryConfig.put("maxMessages", 40);
        return memoryConfig;
    }

    @PostMapping("/memory/update")
    public Map<String, Object> updateMemoryConfig(
            @RequestParam(required = false) Integer maxMessages) {

        log.info("Updating memory configuration");
        Map<String, Object> result = new HashMap<>();
        result.put("type", "MessageWindowChatMemory");
        result.put("repository", "InMemoryChatMemoryRepository");

        if (maxMessages != null) {
            result.put("maxMessages", maxMessages);
        } else {
            result.put("maxMessages", 40);
        }

        result.put("message", "Memory configuration updated");
        return result;
    }

    @GetMapping("/advisor")
    public Map<String, Object> getAdvisorConfig() {
        log.info("Getting advisor configuration");
        Map<String, Object> advisorConfig = new HashMap<>();
        advisorConfig.put("advisor", "MessageChatMemoryAdvisor");
        advisorConfig.put("description", "Provides chat memory for conversations");
        return advisorConfig;
    }
}
