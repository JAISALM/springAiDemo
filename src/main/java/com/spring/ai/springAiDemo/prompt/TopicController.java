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
@RequestMapping("/topic")
public class TopicController {
    private final ChatClient chatClient;

    public TopicController(@Qualifier("ollamaChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }
//http://localhost:8082/topic/blog?topic=football boots
    @GetMapping("/blog")
    public String getBlog(@RequestParam(value = "topic" ,defaultValue = "Java evolution") String topic) {
        log.info("Blog request received for topic: {}", topic);
        var systemInstruction = """
                Blog Post Generator Guidelines:

                1. Length & Purpose: Generate 500-word blog posts that inform and engage general audiences. I

                2. Structure:

                    - Introduction: Hook readers and establish the topic's relevance
                    - Body: Develop 3 main points with supporting evidence and examples
                    - Conclusion: Summarize key takeaways and include a call-to-action

                3. Content Requirements:

                    - Include real-world applications or case studies
                    - Incorporate relevant statistics or data points when appropriate
                    - Explain benefits/implications clearly for non-experts

                4. Tone & Style:

                    - Write in an informative yet conversational voice
                    - Use accessible language while maintaining authority
                    - Break up text with subheadings and short paragraphs

                5. Response Format: Deliver complete, ready-to-publish posts with a suggested title.
                """;
        return chatClient.prompt()
                .user(u -> {
                    u.text("write blog about {topic}");
                    u.param("topic", topic);
                })
                .system(systemInstruction)
                  .call()
                .content();
    }

    //curl "http://localhost:8082/article?framework=AI&points=3&level=advanced"
    @GetMapping("/article")
    public String getArticle(
            @RequestParam(defaultValue = "Spring Boot") String framework,
            @RequestParam(defaultValue = "5") int points,
            @RequestParam(defaultValue = "beginner") String level) {

        log.info("Article request received for framework: {}, points: {}, level: {}", framework, points, level);
        return chatClient.prompt()
                .user(u -> {
                    u.text("Write a {level}-level article about {framework} with {points} key points");
                    u.param("framework", framework);
                    u.param("points", points);
                    u.param("level", level);
                })
                .system("You are a technical writer for software developers.")
                .call()
                .content();
    }
}