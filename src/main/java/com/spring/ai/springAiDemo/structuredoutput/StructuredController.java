package com.spring.ai.springAiDemo.structuredoutput;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StructuredController {
    private final ChatClient chatClient;

    public StructuredController(@Qualifier("ollamaChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/teams")
    public Teams getTeams() {
        return chatClient.prompt()
                .user("List top 5 football teams who won the champions league")
                .call()
                .entity(Teams.class);
    }


}