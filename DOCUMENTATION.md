# Spring AI Demo - Application Documentation

## Overview

**Project Name:** springAiDemo  
**Group ID:** `com.spring.ai`  
**Artifact ID:** `springAiDemo`  
**Version:** `0.0.1-SNAPSHOT`  
**Java Version:** 21  
**Spring Boot Version:** 3.5.9  
**Spring AI Version:** 1.1.2  
**Server Port:** 8082

This is a Spring Boot demo project showcasing **7 major Spring AI capabilities**: chat, prompt engineering, tool use, structured output, chat memory, RAG, and multimodal AI. It uses **two AI providers**: Ollama (local) and OpenAI (via proxy).

---

## AI Model Configuration

### Application Properties (`application.properties`)

| Property | Value | Purpose |
|----------|-------|---------|
| `spring.ai.ollama.base-url` | `http://localhost:11434` | Ollama server URL |
| `spring.ai.ollama.chat.options.model` | `qwen2.5-coder:32b` | Default Ollama chat model |
| `spring.ai.ollama.chat.options.temperature` | `0.7` | Default Ollama temperature |
| `spring.ai.openai.image.options.model` | `dall-e-3` | Default OpenAI image model |
| `spring.ai.chat.client.enabled` | `false` | Disables ChatClient auto-configuration (manual bean creation required) |

### Environment Variables (`.env`)

| Property | Value |
|----------|-------|
| `OPENAI_BASE_URL` | `http://localhost:8099/` (custom proxy/local endpoint) |
| `OPENAI_API_KEY` | `dummy` |
| `OPENAI_MODEL` | `gpt-4` |

### ChatClient Beans (`ChatClientConfig.java`)

The application defines 4 ChatClient beans with distinct configurations:

| Bean Name | Model | Temperature | Max Tokens | Special Features |
|-----------|-------|-------------|------------|-----------------|
| `ollamaChatClient` | `qwen2.5-coder:32b` | 1.0 | Unlimited | Default Ollama client |
| `openaiChatClient` | Default (from env/properties) | 1.0 | Unlimited | OpenAI ChatModel client |
| `textChatClient` | `llama3.2:latest` | 0.7 | 1000 | Has `MessageChatMemoryAdvisor` for conversation memory |
| `visionChatClient` | `bakllava:latest` | 0.3 | 500 | Vision-capable multimodal client |

### Model Architecture Summary

| Layer | Model Type | Example Model(s) | Provider |
|-------|-----------|-----------------|----------|
| Chat | LLM (text) | `qwen2.5-coder:32b`, `llama3.2:latest` | Ollama |
| Vision | Multimodal | `bakllava:latest` | Ollama |
| Embedding | Vector | `mxbai-embed-large` | Ollama |
| Retrieval | Store | `SimpleVectorStore` | Spring AI |
| Image Generation | Image | `dall-e-3` | OpenAI |
| Audio (TTS) | Speech | `tts-1-hd` | OpenAI |

### Chat Memory Configuration

- **Type:** `MessageWindowChatMemory` (sliding window)
- **Repository:** `InMemoryChatMemoryRepository`
- **Max Messages:** 40
- **Advisor:** `MessageChatMemoryAdvisor` (attached to `textChatClient`)

### RAG Configuration (`RagConfiguration.java`)

- **Vector Store:** `SimpleVectorStore` (in-memory)
- **Embedding Model:** Ollama `mxbai-embed-large` (default)
- **Text Splitter:** `TokenTextSplitter`
- **Source Data:** `models.json` (42 AI model entries from 12 companies)
- **Persistence:** `vectorstore.json` (auto-generated at runtime)

---

## REST API Endpoints

### 1. Chat Controller (`/chat`)

Basic chat interactions with varying response styles.

| URL | Method | Return Type | Description |
|-----|--------|-------------|-------------|
| `/chat` | GET | `String` | Returns a single text response about Java threads evolution in 100 sentences |
| `/chat2` | GET | `Flux<String>` | Wraps a single response in a Flux (not truly streaming) |
| `/chat3` | GET | `Flux<String>` | **True streaming** - returns a Flux of tokens for Java threads evolution in 5 points |
| `/chat-stream` | GET | `Flux<String>` | **True streaming** with `text/event-stream` content type (SSE) |
| `/chat-tokens` | GET | `Flux<String>` | **True streaming** with per-token logging to stdout |
| `/code` | GET | `ChatResponse` | Returns the full `ChatResponse` object (not just content) for a banking algorithm request |

---

### 2. Topic Controller (`/topic`)

Prompt engineering with parameterized system and user prompts.

| URL | Method | Parameters | Return Type | Description |
|-----|--------|------------|-------------|-------------|
| `/topic/blog` | GET | `topic` (String, default: "Java evolution") | `String` | Generates a 500-word blog post with structured format (intro, body, conclusion) |
| `/topic/article` | GET | `framework` (String, default: "Spring Boot"), `points` (int, default: 5), `level` (String, default: "beginner") | `String` | Generates a technical article at specified difficulty level with specified number of key points |

---

### 3. AcmeBank Controller (`/bank`)

Domain-specific prompt demonstrating contextual AI behavior.

| URL | Method | Parameters | Return Type | Description |
|-----|--------|------------|-------------|-------------|
| `/bank/loan` | GET | `message` (String, required) | `String` | Acts as a bank loan advisor; only answers loan-related questions, responds with a fallback for unrelated topics |

---

### 4. Structured Output Controller (`/teams`)

AI returning typed Java records instead of free text.

| URL | Method | Return Type | Description |
|-----|--------|-------------|-------------|
| `/teams` | GET | `Teams` (record containing `List<TeamDetails>`) | Returns structured JSON data of top 5 Champions League winning football teams (name, location, league) |

---

### 5. DateTime Controller (Tool Use)

Demonstrates Spring AI tool calling - the AI can invoke Java methods.

| URL | Method | Return Type | Description |
|-----|--------|-------------|-------------|
| `/datetime` | GET | `String` | Calls the AI with the `DateTimeTools` tool, allowing the AI to get the current date/time programmatically |

**Tool Implementation (`DateTimeTools.java`):**
- Annotated with Spring AI `@Tool`
- Provides a method that returns the current date/time as a string
- The ChatClient is configured with this tool, so the AI can decide to call it

---

### 6. Memory Controller (`/memory`)

Conversation context retention across multiple messages.

| URL | Method | Parameters | Return Type | Description |
|-----|--------|------------|-------------|-------------|
| `/memory` | GET | `message` (String, required), `conversationId` (String, required) | `String` | Chat with conversation memory - uses `MessageChatMemoryAdvisor` for context retention. Messages with the same `conversationId` share context |

---

### 7. RAG Controller (`/rag/models`)

Retrieval Augmented Generation - the AI answers questions using a vector store.

| URL | Method | Parameters | Return Type | Description |
|-----|--------|------------|-------------|-------------|
| `/rag/models` | GET | `message` (String, default: "Give me a list of all the models from OpenAI...") | `Models` (record) | Retrieves context from the vector store and returns structured model data (company, model name, context window size) |

**Pipeline:**
1. Source data (`models.json`) is loaded and split using `TokenTextSplitter`
2. Text is embedded using Ollama embedding model
3. Embeddings are stored in `SimpleVectorStore` (persisted to `vectorstore.json`)
4. At query time, the `QuestionAnswerAdvisor` retrieves relevant context from the vector store
5. The retrieved context is injected into the AI prompt for grounded answers

---

### 8. Configuration Controller (`/config`)

Administrative endpoints for inspecting/updating configurations.

| URL | Method | Parameters | Return Type | Description |
|-----|--------|------------|-------------|-------------|
| `/config/list` | GET | None | `Map<String, String>` | Lists all configured ChatClient beans |
| `/config/chat/options` | GET | `clientName` (String: "text", "vision", "ollama", "openai") | `Map<String, Object>` | Returns chat options for the specified client |
| `/config/chat/options/update` | POST | `clientName`, `model`, `temperature`, `maxTokens` | `Map<String, Object>` | Updates chat options (informational only, does not mutate beans) |
| `/config/chat/model` | GET | `modelName` (String: "ollama", "openai") | `Map<String, Object>` | Returns model information for the specified provider |
| `/config/chat/model/update` | POST | `modelName`, `apiUrl`, `apiKey` | `Map<String, Object>` | Updates model configuration (informational only) |
| `/config/memory` | GET | None | `Map<String, Object>` | Returns chat memory configuration details |
| `/config/memory/update` | POST | `maxMessages` (Integer) | `Map<String, Object>` | Updates memory configuration (informational only) |
| `/config/advisor` | GET | None | `Map<String, Object>` | Returns advisor configuration details |

---

### 9. Model Comparison (`/compare`)

| URL | Method | Return Type | Description |
|-----|--------|-------------|-------------|
| `/compare` | GET | `String` | Compares OpenAI GPT-3.5 and Ollama models using the `textChatClient` |

---

### 10. Multimodal - Audio (`/speak`)

Text-to-Speech using OpenAI's TTS model.

| URL | Method | Parameters | Return Type | Description |
|-----|--------|------------|-------------|-------------|
| `/speak` | GET | `text` (String, default: "It's a great time to be a Java & Spring Developer!") | `ResponseEntity<byte[]>` (audio/mpeg) | Text-to-Speech using OpenAI `tts-1-hd` model, voice `ALLOY`, returns MP3 audio |

---

### 11. Multimodal - Image Detection (`/image-to-text`)

Vision task - describes what is seen in an image.

| URL | Method | Return Type | Description |
|-----|--------|-------------|-------------|
| `/image-to-text` | GET | `String` | Vision task using `bakllava` model - describes what is seen in a bundled image (`full-hd-kerala-background.jpg`) |

---

### 12. Multimodal - Image Generation (`/generate-image`)

Generates images from text prompts using DALL-E.

| URL | Method | Parameters | Return Type | Description |
|-----|--------|------------|-------------|-------------|
| `/generate-image` | GET | `prompt` (String, default: "A beautiful sunset over mountains") | `ResponseEntity<Map<String, String>>` | Generates an image using OpenAI `dall-e-3` (1024x1024, HD, vivid style), returns prompt and image URL |

---

## Project Structure

```
src/main/java/com/spring/ai/springAiDemo/
├── SpringAiDemoApplication.java          # Main entry point
├── chat/
│   ├── ChatClientConfig.java              # ChatClient beans, memory, advisors
│   └── ChatController.java                # Chat endpoints (/chat, /chat-stream, etc.)
├── config/
│   └── ConfigurationController.java       # Config inspection/update endpoints (/config/*)
├── data/
│   └── ModelComparison.java               # Model comparison endpoint (/compare)
├── memory/
│   └── MemoryController.java              # Chat memory endpoint (/memory)
├── multimodel/
│   ├── audio/
│   │   └── AudioGenerator.java            # TTS endpoint (/speak)
│   └── image/
│       ├── ImageDetection.java            # Vision endpoint (/image-to-text)
│       └── ImageGeneration.java           # Image gen endpoint (/generate-image)
├── prompt/
│   ├── AcmeBankController.java            # Domain prompt endpoint (/bank/loan)
│   └── TopicController.java               # Blog/article gen endpoints (/topic/*)
├── rag/
│   ├── RagConfiguration.java              # Vector store, embeddings, RAG setup
│   ├── ModelsController.java              # RAG query endpoint (/rag/models)
│   ├── Models.java                        # Structured output record (list)
│   └── Model.java                         # Structured output record (single)
├── structuredoutput/
│   ├── StructuredController.java          # Structured output endpoint (/teams)
│   ├── Teams.java                         # Structured output record
│   └── TeamDetails.java                   # Structured output record
└── tools/
    ├── DateTimeController.java            # Tool use endpoint (/datetime)
    └── DateTimeTools.java                 # @Tool component for date/time
```

---

## Dependencies

### Active

| Dependency | Purpose |
|------------|---------|
| `spring-boot-starter-web` | REST web server (Spring MVC + embedded Tomcat) |
| `spring-ai-starter-model-openai` | OpenAI integration (chat, images, audio TTS) |
| `spring-ai-starter-model-ollama` | Ollama integration (chat, embeddings) |
| `spring-ai-advisors-vector-store` | Vector store advisors for RAG (QuestionAnswerAdvisor) |
| `lombok` | Boilerplate reduction |

### Available but Commented Out

| Dependency | Purpose |
|------------|---------|
| `spring-ai-starter-model-deepseek` | DeepSeek model support |
| `spring-ai-starter-model-huggingface` | HuggingFace model support |

---

## Data Files

| File | Description |
|------|-------------|
| `src/main/resources/data/models.json` | Source data for RAG - 42 AI model entries from 12 companies (OpenAI, Anthropic, Google, Meta, xAI, Mistral, Alibaba, DeepSeek, Cohere, Databricks, AI21, IBM, Amazon) |
| `src/main/resources/data/vectorstore.json` | Persisted vector store (auto-generated at runtime from `models.json`) |
| `src/main/resources/images/full-hd-kerala-background.jpg` | Test image for vision/multimodal tasks |

---

## Key Architectural Decisions

1. **Manual ChatClient Configuration:** `spring.ai.chat.client.enabled=false` disables auto-configuration, requiring all ChatClient beans to be manually defined in `ChatClientConfig.java`.

2. **Multi-Provider Setup:** The application uses both Ollama (local, free) and OpenAI (via proxy at localhost:8099) to demonstrate provider-agnostic Spring AI abstractions.

3. **Provider-Agnostic Clients:** Each ChatClient is injected with a specific `ChatModel` (Ollama or OpenAI) and configured with custom `ChatOptions` (model, temperature, maxTokens).

4. **In-Memory Vector Store:** The RAG pipeline uses `SimpleVectorStore` for simplicity, with JSON persistence for cross-session retention.

5. **Structured Output:** The application demonstrates Spring AI's ability to map AI responses to typed Java records (`Teams`, `TeamDetails`, `Models`, `Model`).

6. **Tool Use via Annotations:** The `DateTimeTools` component uses Spring AI's `@Tool` annotation to expose Java methods to the AI for programmatic execution.

7. **Conversation Memory:** The `MessageChatMemoryAdvisor` enables stateful conversations by maintaining a message window per `conversationId`.
