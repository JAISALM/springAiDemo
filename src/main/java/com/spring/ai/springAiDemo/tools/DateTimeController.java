package com.spring.ai.springAiDemo.tools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@Slf4j
@RestController
public class DateTimeController {
    private final ChatClient chatClient;
    private final DateTimeTools dateTimeTools ;


    public DateTimeController(@Qualifier("textChatClient") ChatClient chatClient, DateTimeTools dateTimeTools) {
        this.chatClient = chatClient;
        this.dateTimeTools = dateTimeTools;
    }

    @GetMapping("/datetime")
    public String getCurrentDateTime() {
        log.info("Fetching current date and time");
        return chatClient.prompt()
                        .user("Get the current date and time in the users timezone.")
                        .tools(dateTimeTools)
                        .call()
                        .content();
    }
}
