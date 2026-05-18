package com.example.wiki_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.wiki_service.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPageIdOrderByCreatedAtAsc(Long pageId);

    Optional<Comment> findByIdAndPageId(Long id, Long pageId);
}
