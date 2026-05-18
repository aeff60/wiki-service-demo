# Controller Test

## ทำไมต้องจำลอง HTTP request?

Controller ทำงานผ่าน HTTP เท่านั้น — annotation เช่น `@GetMapping`, `@RequestParam`, `@RequestBody`
ต้องให้ Spring เป็นคนจัดการ **ไม่สามารถ `new ArticleController()` แล้วเรียก method ตรงๆ ได้**

```
Client → HTTP Request → [Spring ทำงานตรงนี้] → Controller → Service
```

`MockMvc` จำลองส่วน `[Spring]` นี้ให้ — test ได้โดยไม่ต้อง start server จริง

---

## โครงสร้างพื้นฐาน (Spring Boot 4.x)

```java
@ExtendWith(MockitoExtension.class)    // ✅ ใช้ Mockito โดยตรง — ไม่ต้อง boot Spring
class ArticleControllerTest {

    @Mock
    private ArticleService articleService;    // mock service

    private MockMvc mockMvc;                  // สร้างเองใน @BeforeEach

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ArticleController(articleService))  // ✅ inject mock เข้า constructor
                .build();
    }

    @Test
    void getArticles_shouldReturn200() throws Exception {
        // 1. กำหนดว่า mock service จะ return อะไร
        when(articleService.getArticles())
                .thenReturn("{\"articles\": [\"Article 1\"]}");

        // 2. ยิง request + ตรวจผล
        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Article 1")));
    }
}
```

### ทำไม `standaloneSetup` ถึงทำงานได้?

Constructor Injection ใน production code ทำให้ inject mock ได้ง่ายมาก:

```java
// production code — final field + constructor
@RestController
public class ArticleController {
    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;     // ← ส่ง mock เข้าตรงนี้ได้เลย
    }
}
```

`standaloneSetup(new ArticleController(mockService))` สร้าง MockMvc mini-context
เฉพาะ controller นั้น — เร็วกว่า `@WebMvcTest` เดิมด้วย

---

## ยิง Request แบบต่างๆ

```java
// GET ธรรมดา
mockMvc.perform(get("/api/articles"))

// GET + query param
mockMvc.perform(get("/api/articles/search")
        .param("title", "java"))

// GET + header
mockMvc.perform(get("/api/userInfo")
        .header("X-User-Name", "alice"))

// POST + JSON body
mockMvc.perform(post("/api/createArticle")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"title\": \"Java Guide\", \"content\": \"Hello\"}"))

// DELETE + query param
mockMvc.perform(delete("/api/deleteArticle")
        .param("id", "1"))
```

---

## ตรวจผลลัพธ์

```java
.andExpect(status().isOk())           // 200
.andExpect(status().isCreated())      // 201
.andExpect(status().isNoContent())    // 204
.andExpect(status().isBadRequest())   // 400
.andExpect(status().isNotFound())     // 404

.andExpect(content().string(containsString("Article 1")))
.andExpect(content().contentType(MediaType.APPLICATION_JSON))
```

---

## Import ที่ต้องใช้

```java
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;
```

---

## คำสั่งรัน Controller Test

```bash
# รัน controller test เดียว
./mvnw test -Dtest=ArticleControllerTest

# รันพร้อมกับ service test
./mvnw test -Dtest="ArticleServiceTest,ArticleControllerTest"

# รันทั้งหมด
./mvnw test
```

---

## เปรียบเทียบ Service Test vs Controller Test

|                    | Service Test              | Controller Test                       |
|--------------------|---------------------------|---------------------------------------|
| Annotation         | ไม่มี (plain Java)        | `@ExtendWith(MockitoExtension.class)` |
| สร้าง object       | `new ArticleService()`    | `standaloneSetup(new Controller(...))` |
| Service            | ของจริง                   | `@Mock` (จำลอง)                       |
| เรียก method       | โดยตรง                    | `.perform(get(...))`                  |
| ตรวจผล             | `assertTrue(...)`         | `.andExpect(status().isOk())`         |
| ใช้ test อะไร      | Business logic            | HTTP routing + status code            |
| ความเร็ว           | เร็วมาก                   | เร็ว (ไม่ต้อง boot Spring context)    |
