package com.spring.ai.springAiDemo.memory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class MemoryController {

//    ChatModel   → provider-level (OpenAI, Ollama)
//    ChatOptions → model-level (qwen, bakllava)
//    ChatClient  → use-case-level (text, vision, memory)

    private final ChatClient chatClient;

    public MemoryController(@Qualifier("textChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/memory")
    public String getMemory(@RequestParam String message, @RequestParam String conversationId) {
        log.info("Memory request received for conversation: {}", conversationId);
        return chatClient.prompt().user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID,conversationId))
                .call()
                .content();
    }
}
