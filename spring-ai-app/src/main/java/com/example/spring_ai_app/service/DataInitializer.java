package com.example.spring_ai_app.service;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DataInitializer {

    @Bean
    public ApplicationRunner initializeDocuments(
            DocumentIngestionService ingestionService,
            JdbcTemplate jdbcTemplate) {

        return args -> {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM vector_store",
                    Integer.class
            );
//перевірка всієї таблиці, без оновлень і перевірок конкретних файлів
// для перевірки більших кількості фалів, чи не буде це займати більший час запуску..?
// p.s. переробити в майбутньому

            if (count == null || count == 0) {
                ingestionService.ingestDocuments();
            }
        };
    }
}