# DTO — Cheat Sheet

---

## DTO คืออะไร?

**DTO (Data Transfer Object)** คือ class ที่ใช้รับ/ส่งข้อมูลผ่าน API โดยเฉพาะ

ไม่ใช่ business logic ไม่ใช่ database model — เป็นแค่ **ซองจดหมาย** สำหรับข้อมูล

```
Client → [ArticleRequest] → Controller → Service
Client ← [ArticleResponse] ← Controller ← Service
```

---

## ทำไมต้องใช้ DTO?

### ปัญหาเดิม — `Article.java` อยู่ใน `controller` package

```java
// ❌ ArticleService ต้อง import จาก controller ← ผิด layer
import com.example.wiki_service.controller.Article;

public class ArticleService {
    public String createArticle(Article article) { ... }
}
```

แต่ละ layer ควรรู้จักกันผ่าน **dto** ไม่ใช่ผ่าน class ของกันเอง:

```
controller  →  dto  ←  service     ✅ ทั้งคู่รู้จัก dto
controller  →  controller class  ←  service   ❌ service ล้ำเข้า controller
```

### ข้อดีของ DTO

| เหตุผล | คำอธิบาย |
|--------|---------|
| **แยก Layer** | service ไม่ต้อง import จาก controller |
| **ควบคุม Input** | ใส่ validation (`@NotBlank`, `@Size`) บน Request DTO |
| **ควบคุม Output** | เลือกได้ว่าจะ expose field อะไรกลับหา client |
| **ปลอดภัยกว่า** | ไม่ return String JSON ต่อมือ → เสี่ยง injection |

---

## โครงสร้างในโปรเจกต์นี้

```
dto/
  ArticleRequest.java    ← input  (client ส่งมา)
  ArticleResponse.java   ← output (server ส่งกลับ)
```

---

## ArticleRequest — รับข้อมูลจาก client

```java
public class ArticleRequest {

    @NotBlank(message = "title ห้ามว่าง")
    @Size(min = 3, max = 100, message = "title ต้องมี 3-100 ตัวอักษร")
    private String title;

    @NotBlank(message = "content ห้ามว่าง")
    private String content;

    // getter + setter
}
```

Validation annotation จะทำงานก็ต่อเมื่อ controller ใส่ `@Valid` ไว้ด้วย

---

## ArticleResponse — ส่งข้อมูลกลับ client

```java
public class ArticleResponse {
    private String message;

    public ArticleResponse(String message) {
        this.message = message;
    }
    // getter + setter
}
```

Jackson (ที่มากับ Spring) จะแปลง object นี้เป็น JSON ให้อัตโนมัติ:

```json
{ "message": "Article 'Java Guide' created with content: Hello!" }
```

---

## ใช้ใน Controller

```java
@PostMapping("/createArticle")
public ResponseEntity<ArticleResponse> createArticle(
        @Valid @RequestBody ArticleRequest request) {   // ← @Valid เปิด validation

    String message = articleService.createArticle(request);
    return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ArticleResponse(message));        // ← return object ไม่ใช่ String
}
```

### `@Valid` สำคัญมาก

| สถานการณ์ | ผลลัพธ์ |
|----------|---------|
| ใส่ `@Valid` + title ว่าง | `400 Bad Request` อัตโนมัติ ก่อนเข้า method |
| ไม่ใส่ `@Valid` | annotation `@NotBlank` ไม่ทำงาน — รับทุกอย่างได้เลย |

---

## ใช้ใน Service

```java
// เดิม — import จาก controller package ❌
import com.example.wiki_service.controller.Article;
public String createArticle(Article article) { ... }

// ใหม่ — import จาก dto package ✅
import com.example.wiki_service.dto.ArticleRequest;
public String createArticle(ArticleRequest request) { ... }
```

---

## Validation Annotations ที่ใช้บ่อย

| Annotation | ใช้กับ | ความหมาย |
|------------|--------|---------|
| `@NotBlank` | String | ห้ามว่าง ห้าม null ห้าม whitespace |
| `@NotNull` | ทุกชนิด | ห้าม null (แต่ `""` ได้) |
| `@Size(min, max)` | String / Collection | จำกัดความยาว |
| `@Min(n)` / `@Max(n)` | int / long | จำกัดตัวเลข |
| `@Email` | String | ต้องเป็น email format |
| `@Pattern(regexp)` | String | ต้อง match regex |

---

## เปรียบเทียบ: ก่อน vs หลัง DTO

```java
// ❌ ก่อน — return String JSON ต่อมือ
return ResponseEntity.status(201)
        .body("{\"message\": \"" + message + "\"}");
// ปัญหา: ถ้า message มี " อยู่ข้างใน → JSON พัง

// ✅ หลัง — return Object ให้ Jackson แปลง
return ResponseEntity.status(HttpStatus.CREATED)
        .body(new ArticleResponse(message));
// Jackson จัดการ escape ให้อัตโนมัติ ปลอดภัย
```

---

## dependency ที่ต้องมีใน pom.xml

```xml
<!-- ถ้าจะใช้ @NotBlank, @Size, @Valid -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

> โปรเจกต์นี้มีแล้ว — ไม่ต้องเพิ่ม
