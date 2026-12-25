package com.example.spring_ai_app.service;

import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.ai.document.Document;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> loadDocuments() throws IOException {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

        Resource[] resources = resolver.getResources(
                "classpath:documents/*.txt"
        );

        List<Document> documents = new ArrayList<>();

        for (Resource resource : resources) {
            String content = resource.getContentAsString(StandardCharsets.UTF_8);

            documents.add(new Document(content));
        }

        return documents;
    }

    public List<Document> splitDocuments(List<Document> documents) {
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .build();

        return splitter.apply(documents);
    }

    public void saveDocuments(List<Document> documents) {
        vectorStore.add(documents);
    }

    public void ingestDocuments() throws IOException {
        List<Document> documents = loadDocuments();

        List<Document> chunks = splitDocuments(documents);

        saveDocuments(chunks);
    }
}