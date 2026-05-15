package com.example.wiki_service.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.wiki_service.dto.ArticleRequest;
import com.example.wiki_service.dto.ArticleResponse;
import com.example.wiki_service.exception.ArticleNotFoundException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final List<ArticleResponse> articles = new ArrayList<>(List.of(
            new ArticleResponse(1, "Spring Boot คืออะไร", "Framework ของ Java", "Alice"),
            new ArticleResponse(2, "REST API คืออะไร",   "รูปแบบการออกแบบ API", "Bob"),
            new ArticleResponse(3, "Java 21 Features",    "Record, Pattern Matching", "Charlie")
    ));
    private int nextId = 4;

    // GET /api/articles?search=java
    @GetMapping
    public ResponseEntity<List<ArticleResponse>> getAll(
            @RequestParam(required = false) String search) {

        if (search == null) return ResponseEntity.ok(articles);

        List<ArticleResponse> result = articles.stream()
                .filter(a -> a.getTitle().toLowerCase().contains(search.toLowerCase()))
                .toList();
        return ResponseEntity.ok(result);
    }

    // GET /api/articles/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponse> getById(@PathVariable int id) {
        return articles.stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ArticleNotFoundException(id)); // โยน exception → GlobalExceptionHandler จัดการ
    }

    // POST /api/articles   — @Valid ตรวจสอบ ArticleRequest ก่อนเข้า method
    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest request) {
        ArticleResponse created = new ArticleResponse(nextId++, request.getTitle(), request.getContent(), request.getAuthor());
        articles.add(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(created); // 201
    }

    // PUT /api/articles/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> update(
            @PathVariable int id,
            @Valid @RequestBody ArticleRequest request) {

        for (int i = 0; i < articles.size(); i++) {
            if (articles.get(i).getId() == id) {
                ArticleResponse updated = new ArticleResponse(id, request.getTitle(), request.getContent(), request.getAuthor());
                articles.set(i, updated);
                return ResponseEntity.ok(updated);
            }
        }
        throw new ArticleNotFoundException(id);
    }

    // DELETE /api/articles/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        boolean removed = articles.removeIf(a -> a.getId() == id);
        if (!removed) throw new ArticleNotFoundException(id);
        return ResponseEntity.noContent().build(); // 204
    }
}

