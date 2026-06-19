package com.spring.ai.springAiDemo.chat;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
public class ChatController {
    private final ChatClient chatClient;
//all this will work if we have onl,y one chatclient ion out properties and depdnency
    //if we have separate chat client , then spring cannot autowire it
    //then we need this below method
    /*
    * public ChatController(@Qualifier("ollamaChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    } and we need to configure two beans in configuration class
    * */

    //Parameter 0 of constructor in com.spring.ai.springAiDemo.chat.ChatController required a bean of type 'org.springframework.ai.chat.client.ChatClient$Builder' that could not be found.
    //Action:
    //Consider defining a bean of type 'org.springframework.ai.chat.client.ChatClient$Builder' in your configuration.
    //we will get the error for below method since we mentioned spring not to look up for autoconfiguration and we use builder
    //we should use Qualifier here and inject the dependency
    /*public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }*/
    public ChatController(@Qualifier("ollamaChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    @GetMapping("/chat")
    public String chat(){
        log.info("Chat request received");
        return chatClient.prompt().user("tell me about java threads evolution in 100 sentences").call().content();
    }
    @GetMapping("/chat2")
    public Flux<String> chat2() {
        return Flux.just(chatClient.prompt().user("tell me about java threads evolution in 10 sentences").call().content());
    }

    @GetMapping(value = "/chat3")
    public Flux<String> chat3() {
        log.info("Chat3 request received");
        return chatClient.prompt()
                .user("Explain Java threads evolution in 5 points")
                .stream()
                .content();
    }
    @GetMapping(value = "/chat-stream", produces = "text/event-stream")
    public Flux<String> chatStream() {
        log.info("Chat stream request received");
        return chatClient.prompt()
                .user("Explain Java threads evolution in 5sentences")
                .stream()
                .content();
    }

    @GetMapping(value = "/chat-tokens", produces = "text/event-stream")
    public Flux<String> chatTokens() {
        log.info("Chat tokens request received");
        return chatClient.prompt()
                .user("Tell me about Java threads in 5 sentences")
                .stream()
                .content()
                .doOnNext(token -> System.out.println("Token received: " + token));
    }

    @GetMapping(value = "/code")
    public ChatResponse getJoke() {
        log.info("Code generation request received");
        return chatClient.prompt()
                .user("write a small algorithm which is used in modern banking applications")
                .call().chatResponse();
    }
}

