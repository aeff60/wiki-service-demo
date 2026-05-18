# 16 - Refactor Service & Controller ให้ใช้ JPA Repository จริง

## ภาพรวม

ก่อนหน้านี้ `ArticleService` คืนข้อมูล hardcoded (String JSON จำลอง)  
หลังจากมี Entity และ Repository แล้ว เราปรับให้ Service ทำ CRUD จริงกับฐานข้อมูล

---

## ภาพรวม Flow หลัง Refactor

```
Client
  │
  ▼
ArticleController  ← รับ/ส่ง ArticleRequest / ArticleResponse
  │
  ▼
ArticleService     ← business logic, slug generation
  │
  ├── WikiPageRepository  ← findAll, findById, save, deleteById, search
  └── SpaceRepository     ← findById (ตรวจว่า Space มีอยู่จริง)
  │
  ▼
PostgreSQL (table: pages)
```

---

## สรุปความแตกต่าง

| | ก่อน | หลัง |
|---|---|---|
| ArticleService | hardcoded String | ใช้ WikiPageRepository จริง |
| id type | `int` | `Long` (ตรงกับ entity) |
| Response | `String` JSON | `ArticleResponse` DTO ที่มี field ครบ |
| DELETE endpoint | 200 + message | 204 No Content |
| Tests | assert String contains | assert JSON field ด้วย jsonPath |

---

## โค้ดเต็มของแต่ละไฟล์

### `exception/ArticleNotFoundException.java`

เปลี่ยน constructor จาก `int` เป็น `Long` ให้ตรงกับ `WikiPage.id`

```java
package com.example.wiki_service.exception;

public class ArticleNotFoundException extends RuntimeException {
    public ArticleNotFoundException(Long id) {
        super("ไม่พบบทความ id: " + id);
    }
}
```

---

### `dto/ArticleRequest.java`

เพิ่ม field `spaceId` เพราะ `WikiPage` ต้องการ `space_id NOT NULL` ในฐานข้อมูล

```java
package com.example.wiki_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ArticleRequest {

    @Schema(description = "ชื่อบทความ", example = "Spring Boot คืออะไร")
    @NotBlank(message = "title ห้ามว่าง")
    @Size(min = 3, max = 200, message = "title ต้องมี 3-200 ตัวอักษร")
    private String title;

    @Schema(description = "เนื้อหาบทความ", example = "Spring Boot คือ framework สำหรับสร้าง Java web application...")
    @NotBlank(message = "content ห้ามว่าง")
    private String content;

    @Schema(description = "ID ของ Space ที่ต้องการสร้างบทความ", example = "1")
    @NotNull(message = "spaceId ห้ามว่าง")
    private Long spaceId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(Long spaceId) {
        this.spaceId = spaceId;
    }
}
```

---

### `dto/ArticleResponse.java`

เปลี่ยนจากเดิมที่มีแค่ `message: String` มาเป็น field จาก `WikiPage` จริงทั้งหมด  
Constructor รับ `WikiPage` แล้ว map ค่าเองภายใน

```java
package com.example.wiki_service.dto;

import java.time.LocalDateTime;

import com.example.wiki_service.entity.WikiPage;

import io.swagger.v3.oas.annotations.media.Schema;

public class ArticleResponse {

    @Schema(description = "ID ของบทความ", example = "1")
    private Long id;

    @Schema(description = "ชื่อบทความ", example = "Spring Boot คืออะไร")
    private String title;

    @Schema(description = "เนื้อหาบทความ")
    private String content;

    @Schema(description = "Slug ของบทความ", example = "spring-boot-คืออะไร")
    private String slug;

    @Schema(description = "ID ของ Space", example = "1")
    private Long spaceId;

    @Schema(description = "ชื่อ Space", example = "General")
    private String spaceName;

    @Schema(description = "ชื่อผู้เขียน", example = "John Doe")
    private String authorName;

    @Schema(description = "วันที่สร้าง")
    private LocalDateTime createdAt;

    @Schema(description = "วันที่แก้ไขล่าสุด")
    private LocalDateTime updatedAt;

    public ArticleResponse(WikiPage page) {
        this.id = page.getId();
        this.title = page.getTitle();
        this.content = page.getContent();
        this.slug = page.getSlug();
        if (page.getSpace() != null) {
            this.spaceId = page.getSpace().getId();
            this.spaceName = page.getSpace().getName();
        }
        if (page.getAuthor() != null) {
            this.authorName = page.getAuthor().getDisplayName();
        }
        this.createdAt = page.getCreatedAt();
        this.updatedAt = page.getUpdatedAt();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getSlug() { return slug; }
    public Long getSpaceId() { return spaceId; }
    public String getSpaceName() { return spaceName; }
    public String getAuthorName() { return authorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
```

---

### `repository/WikiPageRepository.java`

เพิ่ม 2 derived query methods — Spring Data JPA สร้าง SQL ให้อัตโนมัติจากชื่อ method

```java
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
```

> **Derived query คืออะไร?**  
> Spring Data อ่านชื่อ method แล้วแปลงเป็น SQL เอง เช่น  
> `findByTitleContainingIgnoreCase` → `WHERE LOWER(title) LIKE LOWER('%?%')`

---

### `service/ArticleService.java`

เปลี่ยนจาก hardcoded string มา inject `WikiPageRepository` + `SpaceRepository` ทำ CRUD จริง

```java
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
                .orElseThrow(() -> new RuntimeException("ไม่พบ Space id: " + request.getSpaceId()));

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
```

> **generateSlug** แปลง title เป็น URL-safe string โดยตัดตัวอักษรพิเศษออก  
> แล้วต่อ `System.currentTimeMillis()` ท้ายเพื่อให้ slug ไม่ซ้ำกัน

---

### `controller/ArticleController.java`

ทุก endpoint เปลี่ยนเป็น `ResponseEntity<T>` และใช้ `Long id` แทน `int id`

```java
package com.example.wiki_service.controller;

import com.example.wiki_service.dto.ArticleRequest;
import com.example.wiki_service.dto.ArticleResponse;
import com.example.wiki_service.service.ArticleService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Articles", description = "จัดการบทความ")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @Operation(summary = "ดึงบทความทั้งหมด")
    @GetMapping("/articles")
    public ResponseEntity<List<ArticleResponse>> getArticles() {
        return ResponseEntity.ok(articleService.getAllArticles());
    }

    @Operation(summary = "ดึงบทความตาม id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "พบบทความ"),
        @ApiResponse(responseCode = "404", description = "ไม่พบบทความ")
    })
    @GetMapping("/articles/{id}")
    public ResponseEntity<ArticleResponse> getArticleById(@PathVariable Long id) {
        return ResponseEntity.ok(articleService.getArticleById(id));
    }

    @Operation(summary = "ค้นหาบทความตามชื่อ")
    @GetMapping("/articles/search")
    public ResponseEntity<List<ArticleResponse>> searchArticles(@RequestParam String title) {
        return ResponseEntity.ok(articleService.searchArticles(title));
    }

    @Operation(summary = "ค้นหาบทความตามชื่อและผู้เขียน")
    @GetMapping("/articles/searchByAuthor")
    public ResponseEntity<List<ArticleResponse>> searchArticlesByAuthor(
            @RequestParam String title,
            @RequestParam String author) {
        return ResponseEntity.ok(articleService.searchArticlesByAuthor(title, author));
    }

    @Operation(summary = "แก้ไขชื่อบทความ")
    @ApiResponse(responseCode = "200", description = "แก้ไขสำเร็จ")
    @PutMapping("/updateArticle")
    public ResponseEntity<ArticleResponse> updateArticle(
            @RequestParam Long id,
            @RequestParam String title) {
        return ResponseEntity.ok(articleService.updateArticle(id, title));
    }

    @Operation(summary = "ลบบทความตาม id")
    @Hidden
    @ApiResponse(responseCode = "204", description = "ลบสำเร็จ")
    @DeleteMapping("/deleteArticle")
    public ResponseEntity<Void> deleteArticle(@RequestParam Long id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "สร้างบทความใหม่")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "สร้างสำเร็จ"),
        @ApiResponse(responseCode = "400", description = "ข้อมูลไม่ถูกต้อง")
    })
    @PostMapping("/createArticle")
    public ResponseEntity<ArticleResponse> createArticle(@Valid @RequestBody ArticleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(articleService.createArticle(request));
    }
}
```

---

### `test/.../service/ArticleServiceTest.java`

เขียนใหม่ด้วย Mockito — mock `WikiPageRepository` และ `SpaceRepository` แทนการใช้ hardcoded string

```java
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
```

---

### `test/.../controller/ArticleControllerTest.java`

เขียนใหม่ใช้ `jsonPath` ตรวจ JSON field แทน `containsString` บน String ดิบ

```java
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
```

---

## ตัวอย่าง Request/Response

### POST /api/createArticle
```json
// Request
{
  "title": "Spring Boot คืออะไร",
  "content": "Spring Boot คือ framework...",
  "spaceId": 1
}

// Response 201
{
  "id": 42,
  "title": "Spring Boot คืออะไร",
  "content": "Spring Boot คือ framework...",
  "slug": "spring-boot--1747555200123",
  "spaceId": 1,
  "spaceName": "General",
  "authorName": null,
  "createdAt": "2026-05-18T10:00:00",
  "updatedAt": "2026-05-18T10:00:00"
}
```

### DELETE /api/deleteArticle?id=42
```
Response 204 No Content
```
