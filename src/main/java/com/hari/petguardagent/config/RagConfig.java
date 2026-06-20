package com.hari.petguardagent.config;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class RagConfig {

    private static final String VECTOR_STORE_PATH = System.getProperty("user.home") +
            "/Downloads/petguard-agent/vectorstore.json";

    @Bean
    public SimpleVectorStore vectorStore(GeminiEmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    public CommandLineRunner loadDocuments(SimpleVectorStore vectorStore) {
        return args -> {
            File savedStore = new File(VECTOR_STORE_PATH);

            // If we already saved vectors to disk — load them, no API calls needed
            if (savedStore.exists()) {
                System.out.println(">>> Loading vector store from disk — no API calls needed");
                vectorStore.load(savedStore);
                System.out.println(">>> Vector store loaded from disk successfully");
                return;
            }

            // First time only — embed and save to disk
            System.out.println(">>> First run — embedding documents and saving to disk...");
            ClassPathResource resource = new ClassPathResource("documents/allianz-pet-policy.txt");
            String content = new String(Files.readAllBytes(resource.getFile().toPath()));

            String[] sections = content.split("SECTION ");
            List<Document> documents = new ArrayList<>();
            for (String section : sections) {
                if (!section.trim().isEmpty()) {
                    documents.add(new Document("SECTION " + section.trim()));
                }
            }

            vectorStore.add(documents);
            System.out.println(">>> Embedded " + documents.size() + " sections");

            // Save to disk — next restart loads from file, zero API calls
            vectorStore.save(savedStore);
            System.out.println(">>> Saved vector store to disk: " + VECTOR_STORE_PATH);
        };
    }
}