package com.example.wiki_service.repository;

import com.example.wiki_service.entity.Space;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpaceRepository extends JpaRepository<Space, Long> {

    Optional<Space> findBySlug(String slug);

    List<Space> findByOwnerId(Long ownerId);

    boolean existsBySlug(String slug);
}
