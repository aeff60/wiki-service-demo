package com.example.wiki_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;;

@RestController
@RequestMapping("/api")
public class HelloController {
    @GetMapping("/articles")
    public String getArticles() {
        return "{\"articles\": [\"Article 1\", \"Article 2\", \"Article 3\"]}";
    }

    // Query string : Search articles by title → /api/articles/search?title=java
    @GetMapping("/articles/search")
    public String searchArticles(@RequestParam String title) {
        return "{\"articles\": [\"Search result for '" + title + "'\"]}";
    }
    
}
