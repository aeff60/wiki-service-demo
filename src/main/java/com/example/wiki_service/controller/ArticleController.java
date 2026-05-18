package com.example.wiki_service.controller;

import com.example.wiki_service.dto.ArticleRequest;
import com.example.wiki_service.dto.ArticleResponse;
import com.example.wiki_service.service.ArticleService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Articles", description = "จัดการบทความ")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @Operation(summary = "ดึงบทความทั้งหมด")
    @GetMapping("/articles")
    public ResponseEntity<List<ArticleResponse>> getArticles() {
        return ResponseEntity.ok(articleService.getAllArticles());
    }

    @Operation(summary = "ดึงบทความตาม id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "พบบทความ"),
        @ApiResponse(responseCode = "404", description = "ไม่พบบทความ")
    })
    @GetMapping("/articles/{id}")
    public ResponseEntity<ArticleResponse> getArticleById(@PathVariable Long id) {
        return ResponseEntity.ok(articleService.getArticleById(id));
    }

    @Operation(summary = "ค้นหาบทความตามชื่อ")
    @GetMapping("/articles/search")
    public ResponseEntity<List<ArticleResponse>> searchArticles(@RequestParam String title) {
        return ResponseEntity.ok(articleService.searchArticles(title));
    }

    @Operation(summary = "ค้นหาบทความตามชื่อและผู้เขียน")
    @GetMapping("/articles/searchByAuthor")
    public ResponseEntity<List<ArticleResponse>> searchArticlesByAuthor(
            @RequestParam String title,
            @RequestParam String author) {
        return ResponseEntity.ok(articleService.searchArticlesByAuthor(title, author));
    }

    @Operation(summary = "แก้ไขชื่อบทความ")
    @ApiResponse(responseCode = "200", description = "แก้ไขสำเร็จ")
    @PutMapping("/updateArticle")
    public ResponseEntity<ArticleResponse> updateArticle(
            @RequestParam Long id,
            @RequestParam String title) {
        return ResponseEntity.ok(articleService.updateArticle(id, title));
    }

    @Operation(summary = "ลบบทความตาม id")
    @Hidden
    @ApiResponse(responseCode = "204", description = "ลบสำเร็จ")
    @DeleteMapping("/deleteArticle")
    public ResponseEntity<Void> deleteArticle(@RequestParam Long id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "สร้างบทความใหม่")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "สร้างสำเร็จ"),
        @ApiResponse(responseCode = "400", description = "ข้อมูลไม่ถูกต้อง")
    })
    @PostMapping("/createArticle")
    public ResponseEntity<ArticleResponse> createArticle(@Valid @RequestBody ArticleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(articleService.createArticle(request));
    }
}