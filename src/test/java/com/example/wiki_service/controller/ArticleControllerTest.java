package com.example.wiki_service.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.wiki_service.dto.ArticleResponse;
import com.example.wiki_service.entity.Space;
import com.example.wiki_service.entity.WikiPage;
import com.example.wiki_service.service.ArticleService;

@ExtendWith(MockitoExtension.class)
class ArticleControllerTest {

    @Mock
    private ArticleService articleService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ArticleController(articleService))
                .build();
    }

    private ArticleResponse buildResponse(Long id, String title) {
        Space space = new Space();
        space.setId(1L);
        space.setName("General");
        space.setSlug("general");

        WikiPage page = new WikiPage();
        page.setId(id);
        page.setTitle(title);
        page.setContent("Some content");
        page.setSlug(title.toLowerCase().replace(" ", "-"));
        page.setSpace(space);
        return new ArticleResponse(page);
    }

    @Test
    void getArticles_shouldReturn200WithList() throws Exception {
        when(articleService.getAllArticles())
                .thenReturn(List.of(buildResponse(1L, "Article 1"), buildResponse(2L, "Article 2")));

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Article 1"))
                .andExpect(jsonPath("$[1].title").value("Article 2"));
    }

    @Test
    void getArticleById_shouldReturn200() throws Exception {
        when(articleService.getArticleById(1L))
                .thenReturn(buildResponse(1L, "Spring Guide"));

        mockMvc.perform(get("/api/articles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring Guide"));
    }

    @Test
    void searchArticles_shouldReturn200WithResults() throws Exception {
        when(articleService.searchArticles("java"))
                .thenReturn(List.of(buildResponse(1L, "Java Guide")));

        mockMvc.perform(get("/api/articles/search").param("title", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java Guide"));
    }

    @Test
    void searchArticlesByAuthor_shouldReturn200() throws Exception {
        when(articleService.searchArticlesByAuthor("java", "john"))
                .thenReturn(List.of(buildResponse(1L, "Java Guide")));

        mockMvc.perform(get("/api/articles/searchByAuthor")
                        .param("title", "java")
                        .param("author", "john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java Guide"));
    }

    @Test
    void updateArticle_shouldReturn200() throws Exception {
        when(articleService.updateArticle(anyLong(), anyString()))
                .thenReturn(buildResponse(1L, "New Title"));

        mockMvc.perform(put("/api/updateArticle")
                        .param("id", "1")
                        .param("title", "New Title"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"));
    }

    @Test
    void deleteArticle_shouldReturn204() throws Exception {
        doNothing().when(articleService).deleteArticle(anyLong());

        mockMvc.perform(delete("/api/deleteArticle").param("id", "1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void createArticle_shouldReturn201() throws Exception {
        when(articleService.createArticle(any()))
                .thenReturn(buildResponse(5L, "Java Guide"));

        mockMvc.perform(post("/api/createArticle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Java Guide\", \"content\": \"Hello!\", \"spaceId\": 1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Java Guide"));
    }
}