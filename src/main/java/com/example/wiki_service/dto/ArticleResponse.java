package com.example.wiki_service.dto;

import java.time.LocalDateTime;

import com.example.wiki_service.entity.WikiPage;

import io.swagger.v3.oas.annotations.media.Schema;

public class ArticleResponse {

    @Schema(description = "ID ของบทความ", example = "1")
    private Long id;

    @Schema(description = "ชื่อบทความ", example = "Spring Boot คืออะไร")
    private String title;

    @Schema(description = "เนื้อหาบทความ")
    private String content;

    @Schema(description = "Slug ของบทความ", example = "spring-boot-คืออะไร")
    private String slug;

    @Schema(description = "ID ของ Space", example = "1")
    private Long spaceId;

    @Schema(description = "ชื่อ Space", example = "General")
    private String spaceName;

    @Schema(description = "ชื่อผู้เขียน", example = "John Doe")
    private String authorName;

    @Schema(description = "วันที่สร้าง")
    private LocalDateTime createdAt;

    @Schema(description = "วันที่แก้ไขล่าสุด")
    private LocalDateTime updatedAt;

    public ArticleResponse(WikiPage page) {
        this.id = page.getId();
        this.title = page.getTitle();
        this.content = page.getContent();
        this.slug = page.getSlug();
        if (page.getSpace() != null) {
            this.spaceId = page.getSpace().getId();
            this.spaceName = page.getSpace().getName();
        }
        if (page.getAuthor() != null) {
            this.authorName = page.getAuthor().getDisplayName();
        }
        this.createdAt = page.getCreatedAt();
        this.updatedAt = page.getUpdatedAt();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getSlug() { return slug; }
    public Long getSpaceId() { return spaceId; }
    public String getSpaceName() { return spaceName; }
    public String getAuthorName() { return authorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
