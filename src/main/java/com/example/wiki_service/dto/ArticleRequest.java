package com.example.wiki_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ArticleRequest {

    @NotBlank(message = "title ห้ามว่าง")
    @Size(min = 3, max = 100, message = "title ต้องมี 3-100 ตัวอักษร")
    private String title;

    @NotBlank(message = "content ห้ามว่าง")
    private String content;

    @NotBlank(message = "author ห้ามว่าง")
    private String author;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
}
