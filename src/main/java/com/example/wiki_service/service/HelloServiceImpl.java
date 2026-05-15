package com.example.wiki_service.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class HelloServiceImpl implements HelloService {

    @Override
    public Map<String, String> getHello() {
        return Map.of("message", "Spring Boot is running!");
    }

    @Override
    public Map<String, String> getHealth() {
        return Map.of("status", "OK");
    }

    @Override
    public Map<String, List<String>> getArticles() {
        return Map.of("articles", List.of("Article 1", "Article 2", "Article 3"));
    }

    @Override
    public Map<String, String> getArticleById(String id) {
        return Map.of(
                "id", id,
                "title", "Article " + id,
                "content", "This is the content of Article " + id + "."
        );
    }
}
