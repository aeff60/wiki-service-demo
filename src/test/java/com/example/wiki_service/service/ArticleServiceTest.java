package com.example.wiki_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.wiki_service.dto.ArticleRequest;
import com.example.wiki_service.dto.ArticleResponse;
import com.example.wiki_service.entity.Space;
import com.example.wiki_service.entity.WikiPage;
import com.example.wiki_service.exception.ArticleNotFoundException;
import com.example.wiki_service.repository.SpaceRepository;
import com.example.wiki_service.repository.WikiPageRepository;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private WikiPageRepository wikiPageRepository;

    @Mock
    private SpaceRepository spaceRepository;

    private ArticleService articleService;

    @BeforeEach
    void setUp() {
        articleService = new ArticleService(wikiPageRepository, spaceRepository);
    }

    private WikiPage buildPage(Long id, String title, String content) {
        Space space = new Space();
        space.setId(1L);
        space.setName("General");
        space.setSlug("general");

        WikiPage page = new WikiPage();
        page.setId(id);
        page.setTitle(title);
        page.setContent(content);
        page.setSlug(title.toLowerCase().replace(" ", "-"));
        page.setSpace(space);
        return page;
    }

    @Test
    void getAllArticles_shouldReturnList() {
        when(wikiPageRepository.findAll())
                .thenReturn(List.of(
                        buildPage(1L, "Article 1", "Content 1"),
                        buildPage(2L, "Article 2", "Content 2")
                ));

        List<ArticleResponse> result = articleService.getAllArticles();

        assertEquals(2, result.size());
        assertEquals("Article 1", result.get(0).getTitle());
        assertEquals("Article 2", result.get(1).getTitle());
    }

    @Test
    void getArticleById_shouldReturnArticle() {
        WikiPage page = buildPage(1L, "Spring Guide", "Content here");
        when(wikiPageRepository.findById(1L)).thenReturn(Optional.of(page));

        ArticleResponse result = articleService.getArticleById(1L);

        assertEquals("Spring Guide", result.getTitle());
        assertEquals(1L, result.getId());
    }

    @Test
    void getArticleById_notFound_shouldThrow() {
        when(wikiPageRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ArticleNotFoundException.class, () -> articleService.getArticleById(99L));
    }

    @Test
    void searchArticles_shouldReturnMatchingPages() {
        when(wikiPageRepository.findByTitleContainingIgnoreCase("java"))
                .thenReturn(List.of(buildPage(1L, "Java Guide", "Content")));

        List<ArticleResponse> result = articleService.searchArticles("java");

        assertEquals(1, result.size());
        assertTrue(result.get(0).getTitle().contains("Java"));
    }

    @Test
    void searchArticlesByAuthor_shouldReturnMatchingPages() {
        when(wikiPageRepository.findByTitleContainingIgnoreCaseAndAuthor_DisplayNameContainingIgnoreCase("java", "john"))
                .thenReturn(List.of(buildPage(1L, "Java Guide", "Content")));

        List<ArticleResponse> result = articleService.searchArticlesByAuthor("java", "john");

        assertEquals(1, result.size());
    }

    @Test
    void createArticle_shouldSaveAndReturn() {
        Space space = new Space();
        space.setId(1L);
        space.setName("General");
        space.setSlug("general");

        ArticleRequest request = new ArticleRequest();
        request.setTitle("New Page");
        request.setContent("Content here");
        request.setSpaceId(1L);

        WikiPage saved = buildPage(5L, "New Page", "Content here");

        when(spaceRepository.findById(1L)).thenReturn(Optional.of(space));
        when(wikiPageRepository.save(any(WikiPage.class))).thenReturn(saved);

        ArticleResponse result = articleService.createArticle(request);

        assertEquals("New Page", result.getTitle());
        assertEquals(5L, result.getId());
    }

    @Test
    void updateArticle_shouldUpdateTitle() {
        WikiPage page = buildPage(1L, "Old Title", "Content");
        WikiPage updated = buildPage(1L, "New Title", "Content");

        when(wikiPageRepository.findById(1L)).thenReturn(Optional.of(page));
        when(wikiPageRepository.save(any(WikiPage.class))).thenReturn(updated);

        ArticleResponse result = articleService.updateArticle(1L, "New Title");

        assertEquals("New Title", result.getTitle());
    }

    @Test
    void deleteArticle_shouldDeleteWhenExists() {
        when(wikiPageRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> articleService.deleteArticle(1L));
        verify(wikiPageRepository).deleteById(1L);
    }

    @Test
    void deleteArticle_notFound_shouldThrow() {
        when(wikiPageRepository.existsById(99L)).thenReturn(false);

        assertThrows(ArticleNotFoundException.class, () -> articleService.deleteArticle(99L));
    }
}