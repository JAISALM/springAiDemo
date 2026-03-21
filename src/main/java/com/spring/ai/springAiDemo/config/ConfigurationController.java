package com.spring.ai.springAiDemo.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/config")
public class ConfigurationController {

    private final ChatClient ollamaChatClient;
    private final ChatClient openaiChatClient;
    private final ChatClient textChatClient;
    private final ChatClient visionChatClient;
    private final ChatModel ollamaChatModel;
    private final OpenAiChatModel openAiChatModel;

    public ConfigurationController(
            @Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
            @Qualifier("openaiChatClient") ChatClient openaiChatClient,
            @Qualifier("textChatClient") ChatClient textChatClient,
            @Qualifier("visionChatClient") ChatClient visionChatClient,
            ChatModel ollamaChatModel,
            OpenAiChatModel openAiChatModel) {
        this.ollamaChatClient = ollamaChatClient;
        this.openaiChatClient = openaiChatClient;
        this.textChatClient = textChatClient;
        this.visionChatClient = visionChatClient;
        this.ollamaChatModel = ollamaChatModel;
        this.openAiChatModel = openAiChatModel;
    }

    @GetMapping("/list")
    public Map<String, String> listConfigurations() {
        Map<String, String> config = new HashMap<>();
        config.put("ollama_chat_client", "ollamaChatClient");
        config.put("openai_chat_client", "openaiChatClient");
        config.put("text_chat_client", "textChatClient");
        config.put("vision_chat_client", "visionChatClient");
        config.put("ollama_chat_model", "OllamaChatModel");
        config.put("openai_chat_model", "OpenAiChatModel");
        return config;
    }

    @GetMapping("/chat/options")
    public Map<String, Object> getChatOptions(@RequestParam String clientName) {
        Map<String, Object> options = new HashMap<>();
        
        switch (clientName.toLowerCase()) {
            case "text":
                options.put("client", "textChatClient");
                options.put("model", "llama3.2:latest");
                options.put("temperature", 0.7);
                options.put("maxTokens", 1000);
                break;
            case "vision":
                options.put("client", "visionChatClient");
                options.put("model", "bakllava:latest");
                options.put("temperature", 0.3);
                options.put("maxTokens", 500);
                break;
            case "ollama":
                options.put("client", "ollamaChatClient");
                options.put("model", "default");
                options.put("temperature", 1.0);
                options.put("maxTokens", null);
                break;
            case "openai":
                options.put("client", "openaiChatClient");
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
        Map<String, Object> modelInfo = new HashMap<>();
        
        switch (modelName.toLowerCase()) {
            case "ollama":
                modelInfo.put("name", "ollamaChatModel");
                modelInfo.put("type", "OllamaChatModel");
                modelInfo.put("provider", "ollama");
                modelInfo.put("apiUrl", "http://localhost:11434");
                break;
            case "openai":
                modelInfo.put("name", "openAiChatModel");
                modelInfo.put("type", "OpenAiChatModel");
                modelInfo.put("provider", "openai");
                modelInfo.put("apiUrl", "https://api.openai.com/v1");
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
        Map<String, Object> memoryConfig = new HashMap<>();
        memoryConfig.put("type", "MessageWindowChatMemory");
        memoryConfig.put("repository", "InMemoryChatMemoryRepository");
        memoryConfig.put("maxMessages", 40);
        return memoryConfig;
    }

    @PostMapping("/memory/update")
    public Map<String, Object> updateMemoryConfig(
            @RequestParam(required = false) Integer maxMessages) {
        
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
        Map<String, Object> advisorConfig = new HashMap<>();
        advisorConfig.put("advisor", "MessageChatMemoryAdvisor");
        advisorConfig.put("description", "Provides chat memory for conversations");
        return advisorConfig;
    }
}
