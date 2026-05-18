# Service Test 

## ทำไม Service Test ถึงง่าย?

เพราะ Service ไม่รู้จัก HTTP เลย — test ได้โดย `new ServiceClass()` แล้วเรียก method ตรงๆ
ไม่ต้อง start server ไม่ต้อง mock request/response

---

## โครงสร้าง Test ที่ใช้บ่อย

```java
class ArticleServiceTest {

    private ArticleService articleService;

    @BeforeEach               // รันก่อนทุก test
    void setUp() {
        articleService = new ArticleService();
    }

    @Test
    void methodName_shouldExpectedBehavior() {
        // Arrange — เตรียมข้อมูล
        // Act     — เรียก method ที่ต้องการ test
        // Assert  — ตรวจสอบผลลัพธ์
    }
}
```

---

## Assertions ที่ใช้บ่อย

```java
import static org.junit.jupiter.api.Assertions.*;

// ตรวจว่ามีข้อความนั้นอยู่ใน string
assertTrue(result.contains("Article 1"));

// ตรวจว่าไม่มีข้อความนั้น
assertFalse(result.contains("error"));

// ตรวจว่าเท่ากันพอดี
assertEquals("expected", result);

// ตรวจว่าไม่ใช่ null
assertNotNull(result);

// ตรวจว่าเป็น null
assertNull(result);
```

---

## ตัวอย่าง: Test ArticleService

```java
@Test
void getArticles_shouldReturnAllArticles() {
    String result = articleService.getArticles();
    assertTrue(result.contains("Article 1"));
    assertTrue(result.contains("Article 2"));
}

@Test
void searchArticles_shouldContainTitle() {
    String result = articleService.searchArticles("java");
    assertTrue(result.contains("java"));
}

@Test
void createArticle_shouldContainTitleAndContent() {
    // Arrange
    Article article = new Article();
    article.setTitle("Spring Boot Guide");
    article.setContent("This is the content");

    // Act
    String result = articleService.createArticle(article);

    // Assert
    assertTrue(result.contains("Spring Boot Guide"));
    assertTrue(result.contains("This is the content"));
}
```

---

## การตั้งชื่อ Test

รูปแบบที่แนะนำ: `methodName_shouldExpectedBehavior`

```java
void getArticles_shouldReturnAllArticles()       // ✅
void searchArticles_shouldContainTitle()          // ✅
void createArticle_shouldContainTitleAndContent() // ✅

void test1()      // ❌ ไม่รู้ว่า test อะไร
void testCreate() // ❌ ไม่รู้ว่าคาดหวังอะไร
```

---

## Annotation ที่ใช้ใน JUnit 5

| Annotation    | ความหมาย                              |
|---------------|---------------------------------------|
| `@Test`       | บอกว่า method นี้คือ test             |
| `@BeforeEach` | รันก่อนทุก `@Test` — ใช้ reset state  |
| `@AfterEach`  | รันหลังทุก `@Test`                    |
| `@BeforeAll`  | รันครั้งเดียวก่อน test ทั้งหมด        |
| `@AfterAll`   | รันครั้งเดียวหลัง test ทั้งหมด        |

---

## เปรียบเทียบ: Service Test vs Controller Test

|                   | Service Test          | Controller Test (MockMvc)     |
|-------------------|-----------------------|-------------------------------|
| setup             | `new ServiceClass()`  | `@WebMvcTest` + MockMvc       |
| เรียก method      | โดยตรง                | ผ่าน HTTP (perform/get/post)  |
| ความซับซ้อน       | น้อย                  | มาก                           |
| ใช้ test อะไร     | Business logic        | HTTP routing, status code     |
