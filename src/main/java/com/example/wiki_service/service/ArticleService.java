package com.example.wiki_service.service;

import com.example.wiki_service.dto.ArticleRequest;
import com.example.wiki_service.dto.ArticleResponse;
import com.example.wiki_service.entity.Space;
import com.example.wiki_service.entity.WikiPage;
import com.example.wiki_service.exception.ArticleNotFoundException;
import com.example.wiki_service.repository.SpaceRepository;
import com.example.wiki_service.repository.WikiPageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleService {

    private final WikiPageRepository wikiPageRepository;
    private final SpaceRepository spaceRepository;

    public ArticleService(WikiPageRepository wikiPageRepository, SpaceRepository spaceRepository) {
        this.wikiPageRepository = wikiPageRepository;
        this.spaceRepository = spaceRepository;
    }

    public List<ArticleResponse> getAllArticles() {
        return wikiPageRepository.findAll()
                .stream()
                .map(ArticleResponse::new)
                .toList();
    }

    public ArticleResponse getArticleById(Long id) {
        WikiPage page = wikiPageRepository.findById(id)
                .orElseThrow(() -> new ArticleNotFoundException(id));
        return new ArticleResponse(page);
    }

    public List<ArticleResponse> searchArticles(String title) {
        return wikiPageRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(ArticleResponse::new)
                .toList();
    }

    public List<ArticleResponse> searchArticlesByAuthor(String title, String author) {
        return wikiPageRepository
                .findByTitleContainingIgnoreCaseAndAuthor_DisplayNameContainingIgnoreCase(title, author)
                .stream()
                .map(ArticleResponse::new)
                .toList();
    }

    public ArticleResponse createArticle(ArticleRequest request) {
        Space space = spaceRepository.findById(request.getSpaceId())
                .orElseThrow(() -> new RuntimeException("\u0e44\u0e21\u0e48\u0e1e\u0e1a Space id: " + request.getSpaceId()));

        WikiPage page = new WikiPage();
        page.setTitle(request.getTitle());
        page.setContent(request.getContent());
        page.setSlug(generateSlug(request.getTitle()));
        page.setSpace(space);

        return new ArticleResponse(wikiPageRepository.save(page));
    }

    public ArticleResponse updateArticle(Long id, String title) {
        WikiPage page = wikiPageRepository.findById(id)
                .orElseThrow(() -> new ArticleNotFoundException(id));
        page.setTitle(title);
        return new ArticleResponse(wikiPageRepository.save(page));
    }

    public void deleteArticle(Long id) {
        if (!wikiPageRepository.existsById(id)) {
            throw new ArticleNotFoundException(id);
        }
        wikiPageRepository.deleteById(id);
    }

    private String generateSlug(String title) {
        String base = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-");
        return base + "-" + System.currentTimeMillis();
    }
}

