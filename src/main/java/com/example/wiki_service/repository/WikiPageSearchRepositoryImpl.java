package com.example.wiki_service.repository;

import com.example.wiki_service.entity.WikiPage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class WikiPageSearchRepositoryImpl implements WikiPageSearchRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    @SuppressWarnings("unchecked")
    public List<WikiPage> searchPages(String keyword, Long spaceId) {
        String sql = """
                SELECT * FROM pages
                WHERE space_id = :spaceId
                  AND search_vector @@ plainto_tsquery('english', :keyword)
                ORDER BY ts_rank(search_vector, plainto_tsquery('english', :keyword)) DESC
                """;

        return em.createNativeQuery(sql, WikiPage.class)
                .setParameter("spaceId", spaceId)
                .setParameter("keyword", keyword)
                .getResultList();
    }
}
