package com.example.wiki_service.service;

import java.util.List;
import java.util.Map;

public interface HelloService {
    Map<String, String> getHello();
    Map<String, String> getHealth();
    Map<String, List<String>> getArticles();
    Map<String, String> getArticleById(String id);
}
