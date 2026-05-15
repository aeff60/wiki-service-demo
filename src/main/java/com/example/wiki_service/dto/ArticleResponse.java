package com.example.wiki_service.dto;

public class ArticleResponse {
    private int id;
    private String title;
    private String content;
    private String author;

    public ArticleResponse(int id, String title, String content, String author) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.author = author;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getAuthor() { return author; }
}
