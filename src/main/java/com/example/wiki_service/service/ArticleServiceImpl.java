// package com.example.wiki_service.service;

// import java.util.ArrayList;
// import java.util.List;
// import java.util.Optional;
// import java.util.concurrent.atomic.AtomicLong;

// import org.springframework.stereotype.Service;

// import com.example.wiki_service.dto.ArticleRequest;
// import com.example.wiki_service.dto.ArticleResponse;

// @Service
// public class ArticleServiceImpl implements ArticleService {

//     // จำลองฐานข้อมูลด้วย in-memory list
//     private final List<ArticleResponse> articles = new ArrayList<>();
//     private final AtomicLong idCounter = new AtomicLong(1);

//     public ArticleServiceImpl() {
//         articles.add(new ArticleResponse(idCounter.getAndIncrement(), "Spring Boot คืออะไร", "Spring Boot เป็น framework ของ Java", "Alice"));
//         articles.add(new ArticleResponse(idCounter.getAndIncrement(), "REST API คืออะไร", "REST คือรูปแบบการออกแบบ API", "Bob"));
//         articles.add(new ArticleResponse(idCounter.getAndIncrement(), "Java 21 Features", "Record, Pattern Matching และอื่นๆ", "Charlie"));
//     }

//     @Override
//     public List<ArticleResponse> findAll(String search) {
//         if (search == null || search.isBlank()) {
//             return articles;
//         }
//         String keyword = search.toLowerCase();
//         return articles.stream()
//                 .filter(a -> a.getTitle().toLowerCase().contains(keyword)
//                           || a.getContent().toLowerCase().contains(keyword))
//                 .toList();
//     }

//     @Override
//     public Optional<ArticleResponse> findById(Long id) {
//         return articles.stream().filter(a -> a.getId().equals(id)).findFirst();
//     }

//     @Override
//     public ArticleResponse create(ArticleRequest request) {
//         ArticleResponse newArticle = new ArticleResponse(
//                 idCounter.getAndIncrement(),
//                 request.getTitle(),
//                 request.getContent(),
//                 request.getAuthor()
//         );
//         articles.add(newArticle);
//         return newArticle;
//     }

//     @Override
//     public Optional<ArticleResponse> update(Long id, ArticleRequest request) {
//         for (int i = 0; i < articles.size(); i++) {
//             if (articles.get(i).getId().equals(id)) {
//                 ArticleResponse updated = new ArticleResponse(id, request.getTitle(), request.getContent(), request.getAuthor());
//                 articles.set(i, updated);
//                 return Optional.of(updated);
//             }
//         }
//         return Optional.empty();
//     }

//     @Override
//     public boolean delete(Long id) {
//         return articles.removeIf(a -> a.getId().equals(id));
//     }
// }
