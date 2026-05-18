package com.example.wiki_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "page_revisions")
public class PageRevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id", nullable = false)
    private WikiPage page;

    @Column(columnDefinition = "TEXT")
    private String contentSnapshot;

    @Column(nullable = false)
    private int version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "editor_id")
    private User editor;

    @CreationTimestamp
    private LocalDateTime savedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public WikiPage getPage() { return page; }
    public void setPage(WikiPage page) { this.page = page; }

    public String getContentSnapshot() { return contentSnapshot; }
    public void setContentSnapshot(String contentSnapshot) { this.contentSnapshot = contentSnapshot; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public User getEditor() { return editor; }
    public void setEditor(User editor) { this.editor = editor; }

    public LocalDateTime getSavedAt() { return savedAt; }
}
