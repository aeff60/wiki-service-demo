package com.example.wiki_service.repository;

import com.example.wiki_service.entity.PageRevision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PageRevisionRepository extends JpaRepository<PageRevision, Long> {

    List<PageRevision> findByPageIdOrderBySavedAtDesc(Long pageId);

    Optional<PageRevision> findFirstByPageIdOrderByVersionDesc(Long pageId);

    Optional<PageRevision> findByIdAndPageId(Long id, Long pageId);
}
