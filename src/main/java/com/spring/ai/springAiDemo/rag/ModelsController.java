package com.spring.ai.springAiDemo.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ModelsController {
    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    /*ChatModel        → provider capability
    ChatClient       → reusable execution shell
    ChatOptions      → defaults
    Advisors         → per-call behavior
    Memory           → cross-call state
    VectorStore      → retrieval strategy
*/
//spring does not allow us to mutate the chatClient , so we need to appnd the vectorSpace at request level maybe
    //below code wont work
    /*public ModelsController(@Qualifier("textChatClient") ChatClient chatClient, VectorStore vectorStore) {
        this.chatClient = chatClient.builder()
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .build();
    }*/

    public ModelsController(@Qualifier("textChatClient") ChatClient chatClient,VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

    @GetMapping("/rag/models")
    public Models faq(@RequestParam(value = "message", defaultValue = "Give me a list of all the models from OpenAI along with their context window.") String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .call()
                .entity(Models.class);
    }
}
