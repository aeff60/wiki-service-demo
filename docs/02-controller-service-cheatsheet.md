# Controller & Service Layer


## หน้าที่ของแต่ละ Layer

| Layer          | หน้าที่                                              | ไม่ควรทำ                        |
|----------------|------------------------------------------------------|---------------------------------|
| **Controller** | รับ HTTP request → เรียก Service → ส่ง response กลับ | ใส่ business logic              |
| **Service**    | เก็บ business logic ทั้งหมด                          | รู้จัก HTTP (request/response)  |

---

## โครงสร้างไฟล์

```
controller/
  ArticleController.java   ← @RestController
  UserController.java
service/
  ArticleService.java      ← @Service
  UserService.java
```

---

## Annotation ที่ใช้

| Annotation        | ใช้ที่ไหน   | ความหมาย                                      |
|-------------------|-------------|-----------------------------------------------|
| `@RestController` | Controller  | บอก Spring ว่า class นี้รับ HTTP request      |
| `@Service`        | Service     | บอก Spring ว่า class นี้เป็น business logic   |
| `@RequestMapping` | Controller  | กำหนด base path เช่น `/api`                  |

---

## ตัวอย่างโค้ด

### Service — เก็บ logic ล้วนๆ

```java
@Service
public class ArticleService {

    public String getArticles() {
        return "{\"articles\": [\"Article 1\", \"Article 2\"]}";
    }

    public String createArticle(Article article) {
        return "Article '" + article.getTitle() + "' created!";
    }
}
```

### Controller — รับ request แล้วโยนให้ Service

```java
@RestController
@RequestMapping("/api")
public class ArticleController {

    private final ArticleService articleService;

    // Constructor Injection (best practice)
    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/articles")
    public String getArticles() {
        return articleService.getArticles();  // แค่เรียก service
    }

    @PostMapping("/createArticle")
    public ResponseEntity<String> createArticle(@RequestBody Article article) {
        String message = articleService.createArticle(article);  // logic อยู่ใน service
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("{\"message\": \"" + message + "\"}");
    }
}
```

---

## Constructor Injection vs @Autowired

```java
// ❌ แบบเก่า — ไม่แนะนำ
@Autowired
private ArticleService articleService;

// ✅ แบบที่แนะนำ — Constructor Injection
private final ArticleService articleService;

public ArticleController(ArticleService articleService) {
    this.articleService = articleService;
}
```

ทำไม Constructor Injection ดีกว่า:
- `final` field → ป้องกันการเปลี่ยนค่าภายหลัง
- ทดสอบง่ายกว่า — ส่ง mock เข้า constructor ได้เลย
- เห็น dependency ชัดเจน

---

## เปรียบเทียบก่อนและหลังแยก Layer

**ก่อน (ทุกอย่างอยู่ใน Controller):**
```java
@GetMapping("/articles")
public String getArticles() {
    // logic อยู่ใน controller โดยตรง
    return "{\"articles\": [\"Article 1\", \"Article 2\"]}";
}
```

**หลัง (แยก Service):**
```java
// Controller — แค่รับ-ส่ง
@GetMapping("/articles")
public String getArticles() {
    return articleService.getArticles();
}

// Service — เก็บ logic
public String getArticles() {
    return "{\"articles\": [\"Article 1\", \"Article 2\"]}";
}
```

---

## ข้อดีของการแยก Layer

| ข้อดี             | อธิบาย                                                       |
|-------------------|--------------------------------------------------------------|
| **แก้ง่าย**       | logic อยู่ที่เดียว ไม่กระจาย                                |
| **ทดสอบง่าย**     | test Service ได้โดยไม่ต้อง mock HTTP                        |
| **นำกลับมาใช้ได้** | Controller หลายตัวเรียก Service เดียวกันได้                |
