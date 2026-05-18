package com.example.wiki_service.repository;

import com.example.wiki_service.entity.WikiPage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WikiPageRepository extends JpaRepository<WikiPage, Long>, WikiPageSearchRepository {

    List<WikiPage> findBySpaceId(Long spaceId);

    List<WikiPage> findBySpaceIdAndParentIsNull(Long spaceId);

    List<WikiPage> findByParentId(Long parentId);

    Optional<WikiPage> findBySlug(String slug);

    Optional<WikiPage> findByIdAndSpaceId(Long id, Long spaceId);

    List<WikiPage> findByTitleContainingIgnoreCase(String title);

    List<WikiPage> findByTitleContainingIgnoreCaseAndAuthor_DisplayNameContainingIgnoreCase(
            String title, String authorName);
}
