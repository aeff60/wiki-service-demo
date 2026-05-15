package com.example.wiki_service.service;

import java.util.List;
import java.util.Optional;

import com.example.wiki_service.dto.ArticleRequest;
import com.example.wiki_service.dto.ArticleResponse;

public interface ArticleService {
    List<ArticleResponse> findAll(String search);
    Optional<ArticleResponse> findById(Long id);
    ArticleResponse create(ArticleRequest request);
    Optional<ArticleResponse> update(Long id, ArticleRequest request);
    boolean delete(Long id);
}
