package com.example.wiki_service.repository;

import com.example.wiki_service.entity.WikiPage;

import java.util.List;

public interface WikiPageSearchRepository {
    List<WikiPage> searchPages(String keyword, Long spaceId);
}
