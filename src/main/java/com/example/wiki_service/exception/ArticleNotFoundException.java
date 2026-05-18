package com.example.wiki_service.exception;

public class ArticleNotFoundException extends RuntimeException {
    public ArticleNotFoundException(Long id) {
        super("ไม่พบบทความ id: " + id);
    }
}



