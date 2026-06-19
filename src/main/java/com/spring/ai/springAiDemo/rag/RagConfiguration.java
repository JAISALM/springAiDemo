package com.spring.ai.springAiDemo.rag;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Configuration
@ConditionalOnBean(EmbeddingModel.class)
public class RagConfiguration {
    private static final Logger log = LoggerFactory.getLogger(RagConfiguration.class);
    private final String vectorStoreName="vectorstore.json";

    @Value("classpath:/data/models.json")
    private Resource models;
    //Spring AI’s default Ollama embedding model is = mxbai-embed-large

    //we need to pull this into our local before running this
    //ollama pull mxbai-embed-large

    /*| Layer     | Model type | Example           |
            | --------- | ---------- | ----------------- |
            | Chat      | LLM        | qwen2.5-coder     |
            | Vision    | Multimodal | bakllava          |
            | Embedding | Vector     | mxbai-embed-large |
            | Retrieval | Store      | SimpleVectorStore |*/

    @Bean
    //embedding models converts the text ino float value we store in database
    SimpleVectorStore simpleVectorStore(EmbeddingModel embeddingModel) {
        log.info("Creating SimpleVectorStore with embedding model");
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(embeddingModel).build();
        var vectorStoreFile = getVectorStoreFile();
        if (vectorStoreFile.exists()) {
            log.info("Vector store file already exists: {}", vectorStoreFile);
            simpleVectorStore.load(vectorStoreFile);
        }else{
            log.info("Creating new vector store file: {}", vectorStoreFile);
            TextReader textReader = new TextReader(models);
            textReader.getCustomMetadata().put("filename","models.txt");
            List<Document> documents = textReader.read();
            TokenTextSplitter tokenSplitter = new TokenTextSplitter();
            List<Document> splitDocuments = tokenSplitter.apply(documents);

            simpleVectorStore.add(splitDocuments);
            simpleVectorStore.save(vectorStoreFile);
        }
        return simpleVectorStore;
    }

    // private File getVectorStoreFile() {
    //     Path path = Paths.get("src","main","resources","data");
    //     String absolutePath = path.toFile().getAbsolutePath() + "/" + vectorStoreName;
    //     return new File(absolutePath);
    // }
    private File getVectorStoreFile() {
        String userDir = System.getProperty("user.dir");
        Path basePath = Paths.get(userDir, "src", "main", "resources", "data");
        if (!basePath.toFile().exists()) {
            basePath = Paths.get(userDir, "springAiDemo", "src", "main", "resources", "data");
        }
        return basePath.resolve(vectorStoreName).toFile();
    }
}
