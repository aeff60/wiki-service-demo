package com.example.wiki_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ArticleRequest {

    @Schema(description = "ชื่อบทความ", example = "Spring Boot คืออะไร")
    @NotBlank(message = "title ห้ามว่าง")
    @Size(min = 3, max = 200, message = "title ต้องมี 3-200 ตัวอักษร")
    private String title;

    @Schema(description = "เนื้อหาบทความ", example = "Spring Boot คือ framework สำหรับสร้าง Java web application...")
    @NotBlank(message = "content ห้ามว่าง")
    private String content;

    @Schema(description = "ID ของ Space ที่ต้องการสร้างบทความ", example = "1")
    @NotNull(message = "spaceId ห้ามว่าง")
    private Long spaceId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(Long spaceId) {
        this.spaceId = spaceId;
    }
}
