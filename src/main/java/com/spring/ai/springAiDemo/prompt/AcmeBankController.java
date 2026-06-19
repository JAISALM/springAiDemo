package com.spring.ai.springAiDemo.prompt;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/bank")
public class AcmeBankController {
    private final ChatClient chatClient;

    /*public AcmeBankController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }*/
    public AcmeBankController(@Qualifier("ollamaChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/loan")
    public String getLoan(@RequestParam String message) {
        log.info("Loan inquiry received: {}", message);
        var systemInstruction = """
                You are a bank loan advisor. You will answer questions about loan process in banks.
                Please answer in 5 sentences.
                You can only answer questions related to loan process or eligibility.
                if asked about loan process, please provide a detailed explanation.
                if asked about loan eligibility, please provide a general guideline.
                if asked about anything else, respond with "I'm sorry, I can't help with that."
                """;
        return chatClient.prompt()
                .user(message)
                .system(systemInstruction)
                .call()
                .content();
    }
}
