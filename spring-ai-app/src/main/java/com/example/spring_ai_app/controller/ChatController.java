package com.example.spring_ai_app.controller;

import com.example.spring_ai_app.service.DocumentSearchService;
import org.springframework.ai.document.Document;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
class ChatController {
    private final ChatClient chatClient;
    private final DocumentSearchService searchService;

    public ChatController(
            ChatClient.Builder chatClientBuilder,
            DocumentSearchService searchService) {

        this.chatClient = chatClientBuilder.build();
        this.searchService = searchService;
    }


    @GetMapping("/ai")
    String generation(@RequestParam("message") String userInput) {
        return chatClient.prompt()
                .user(userInput)
                .call()
                .content();
    }

    @GetMapping("/documents/search")
    List<Document> search(@RequestParam("query") String query) {
        return searchService.search(query);
    }
// чи треба виміряти час кожного етапу на примітивному rag?
    @GetMapping("/rag")
    String rag(@RequestParam("message") String userInput) {

        List<Document> documents = searchService.search(userInput);

        String context = documents.stream()
                .map(Document::getText)
                .collect(java.util.stream.Collectors.joining("\n\n"));

        return chatClient.prompt()
                .system("""
                    Ти асистент, який відповідає на запитання
                    на основі наданого контексту.

                    Використовуй лише інформацію з контексту.
                    Якщо відповіді немає в контексті,
                    чесно скажи про це.
                    Відповідай зрозумілою мовою.
                    """)
                .user("""
                    Контекст:
                    %s

                    Запитання користувача:
                    %s
                    """.formatted(context, userInput))
                .call()
                .content();
    }
}
