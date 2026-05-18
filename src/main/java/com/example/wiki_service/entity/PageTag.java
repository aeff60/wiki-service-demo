package com.example.wiki_service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "page_tags")
public class PageTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "page_id")
    private WikiPage page;

    @ManyToOne
    @JoinColumn(name = "tag_id")
    private Tag tag;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public WikiPage getPage() { return page; }
    public void setPage(WikiPage page) { this.page = page; }

    public Tag getTag() { return tag; }
    public void setTag(Tag tag) { this.tag = tag; }
}
