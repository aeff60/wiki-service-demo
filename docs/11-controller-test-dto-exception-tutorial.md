# ทดสอบ Controller ที่มี DTO, Validation และ Exception

เมื่อ Controller ใช้ `@Valid` และโยน custom exception  
test ธรรมดาแบบเดิม **ยังรันได้** แต่จะไม่ครอบคลุม 2 กรณีสำคัญ:

| กรณี | ถ้าไม่ตั้งค่าเพิ่ม จะเกิดอะไร |
|------|-------------------------------|
| ส่งข้อมูลไม่ถูกต้อง (validation fail) | ได้ 400 แต่ response body **ไม่ใช่** `ErrorResponse` |
| โยน `ArticleNotFoundException` | ได้ 500 แทนที่จะเป็น 404 |

เหตุผล: `standaloneSetup` สร้างแค่ controller เดียว — ไม่รู้จัก `GlobalExceptionHandler`

---

## โครงสร้างไฟล์ที่เกี่ยวข้อง

```
controller/
  ArticleController.java        ← @Valid, throw ArticleNotFoundException
dto/
  ArticleRequest.java           ← @NotBlank, @Size
  ArticleResponse.java          ← response body
  ErrorResponse.java            ← error body มาตรฐาน
exception/
  ArticleNotFoundException.java ← custom exception
  GlobalExceptionHandler.java   ← @RestControllerAdvice
test/
  ArticleControllerTest.java    ← ไฟล์ที่จะเขียนใหม่
```

---

## ขั้นตอนที่ 1 — เพิ่ม GlobalExceptionHandler เข้า standaloneSetup

```java
@BeforeEach
void setUp() {
    mockMvc = MockMvcBuilders
            .standaloneSetup(new ArticleController(articleService))
            .setControllerAdvice(new GlobalExceptionHandler()) // ✅ เพิ่มบรรทัดนี้
            .build();
}
```

แค่บรรทัดเดียว — MockMvc จะรู้จัก `GlobalExceptionHandler` และแปลง exception ให้ถูกต้อง

---

## ขั้นตอนที่ 2 — ทดสอบ Validation (400)

### กรณีที่ 1: ส่ง field ว่าง → ต้องได้ 400

```java
@Test
void createArticle_whenTitleIsBlank_shouldReturn400() throws Exception {
    mockMvc.perform(post("/api/createArticle")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {
                              "title": "",
                              "content": "เนื้อหา"
                            }
                            """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("ข้อมูลไม่ถูกต้อง"))
            .andExpect(jsonPath("$.errors[0]").value("title: title ห้ามว่าง"));
}
```

### กรณีที่ 2: title สั้นเกิน (@Size min = 3) → ต้องได้ 400

```java
@Test
void createArticle_whenTitleTooShort_shouldReturn400() throws Exception {
    mockMvc.perform(post("/api/createArticle")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {
                              "title": "Hi",
                              "content": "เนื้อหา"
                            }
                            """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors[0]").value("title: title ต้องมี 3-100 ตัวอักษร"));
}
```

### กรณีที่ 3: field ครบถ้วน → ต้องได้ 201

```java
@Test
void createArticle_whenValid_shouldReturn201() throws Exception {
    when(articleService.createArticle(any(ArticleRequest.class)))
            .thenReturn("Article 'Spring Boot Guide' created!");

    mockMvc.perform(post("/api/createArticle")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {
                              "title": "Spring Boot Guide",
                              "content": "เนื้อหาบทความ"
                            }
                            """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.message").value("Article 'Spring Boot Guide' created!"));
}
```

---

## ขั้นตอนที่ 3 — ทดสอบ Custom Exception (404)

Controller โยน `ArticleNotFoundException` → `GlobalExceptionHandler` แปลงเป็น 404:

```java
@Test
void getById_whenNotFound_shouldReturn404() throws Exception {
    when(articleService.getArticleById(999))
            .thenThrow(new ArticleNotFoundException(999)); // mock ให้โยน exception

    mockMvc.perform(get("/api/articles/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value("ไม่พบบทความ id: 999"))
            .andExpect(jsonPath("$.errors").isEmpty());
}
```

---

## ขั้นตอนที่ 4 — ตรวจสอบ ErrorResponse ด้วย jsonPath

`jsonPath("$.fieldName")` ใช้ดึงค่าจาก JSON response:

```java
// JSON ที่ได้รับจาก server:
// {
//   "status": 400,
//   "message": "ข้อมูลไม่ถูกต้อง",
//   "errors": ["title: title ห้ามว่าง"],
//   "timestamp": "2026-05-17T10:00:00"
// }

.andExpect(jsonPath("$.status").value(400))
.andExpect(jsonPath("$.message").value("ข้อมูลไม่ถูกต้อง"))
.andExpect(jsonPath("$.errors").isArray())
.andExpect(jsonPath("$.errors[0]").value("title: title ห้ามว่าง"))
.andExpect(jsonPath("$.errors", hasSize(1)))     // ตรวจจำนวน error
.andExpect(jsonPath("$.errors").isEmpty())       // ตรวจว่าว่าง (404 case)
.andExpect(jsonPath("$.timestamp").exists())     // ตรวจว่ามี field นี้
```

**import ที่ต้องเพิ่ม:**

```java
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.hasSize;
```

---

## โค้ดเต็ม — ArticleControllerTest (พร้อมใช้)

```java
package com.example.wiki_service.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.wiki_service.dto.ArticleRequest;
import com.example.wiki_service.exception.ArticleNotFoundException;
import com.example.wiki_service.exception.GlobalExceptionHandler;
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
                .setControllerAdvice(new GlobalExceptionHandler()) // ← สำคัญ!
                .build();
    }

    // --- Happy Path ---

    @Test
    void createArticle_whenValid_shouldReturn201() throws Exception {
        when(articleService.createArticle(any(ArticleRequest.class)))
                .thenReturn("Article 'Spring Boot Guide' created!");

        mockMvc.perform(post("/api/createArticle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Spring Boot Guide",
                                  "content": "เนื้อหาบทความ"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Article 'Spring Boot Guide' created!"));
    }

    // --- Validation Error (400) ---

    @Test
    void createArticle_whenTitleIsBlank_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/createArticle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "content": "เนื้อหา"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("ข้อมูลไม่ถูกต้อง"))
                .andExpect(jsonPath("$.errors", hasSize(1)));
    }

    @Test
    void createArticle_whenTitleTooShort_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/createArticle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Hi",
                                  "content": "เนื้อหา"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0]").value("title: title ต้องมี 3-100 ตัวอักษร"));
    }

    // --- Not Found (404) ---

    @Test
    void getById_whenNotFound_shouldReturn404() throws Exception {
        when(articleService.getArticleById(999))
                .thenThrow(new ArticleNotFoundException(999));

        mockMvc.perform(get("/api/articles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("ไม่พบบทความ id: 999"))
                .andExpect(jsonPath("$.errors").isEmpty());
    }
}
```

---

## สรุปความแตกต่างจาก test ธรรมดา

| สิ่งที่เพิ่ม | เหตุผล |
|-------------|--------|
| `.setControllerAdvice(new GlobalExceptionHandler())` | ให้ MockMvc รู้จัก handler — exception → ErrorResponse ถูกต้อง |
| `jsonPath("$.status")` แทน `content().string(...)` | ตรวจ JSON field เจาะจงได้แม่นยำกว่า |
| ไม่ต้อง `when(...)` สำหรับ validation test | Spring โยน exception ก่อนเข้าถึง service เลย |
| `thenThrow(new ArticleNotFoundException(...))` | จำลองว่า service หา id ไม่เจอ |

> **จุดสำคัญ:** validation test ไม่ต้อง mock service เพราะ `@Valid` ทำงานก่อนที่ Spring จะเรียก service
