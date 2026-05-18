# HTTP Methods, Status Codes, Path, Query String, Header, Body

## ภาพรวมก่อนเริ่ม

เวลาส่ง HTTP request มาที่ server มีส่วนประกอบหลักดังนี้:

```
GET /api/articles/5?lang=th HTTP/1.1
Host: localhost:8080
X-Request-ID: abc-123          ← Header
Content-Type: application/json  ← Header

{ "title": "..." }              ← Body (มีเฉพาะ POST/PUT)
```

| ส่วน | ตัวอย่าง | annotation ใน Spring |
|------|---------|----------------------|
| **Dynamic Path** | `/articles/{id}` | `@PathVariable` |
| **Query String** | `?search=java&page=1` | `@RequestParam` |
| **Header** | `X-Request-ID: abc` | `@RequestHeader` |
| **Body** | `{ "title": "..." }` | `@RequestBody` |

---

## HTTP Methods และ Status Code ที่ควรรู้

| Method | ใช้ทำอะไร | Status Code ที่ตอบกลับ |
|--------|-----------|------------------------|
| `GET` | ดึงข้อมูล | 200 OK, 404 Not Found |
| `POST` | สร้างข้อมูลใหม่ | 201 Created |
| `PUT` | แก้ไขข้อมูล (ทั้งชิ้น) | 200 OK, 404 Not Found |
| `DELETE` | ลบข้อมูล | 204 No Content, 404 Not Found |

---

## โครงสร้างไฟล์ที่สร้างในบทนี้

```
dto/
  ArticleRequest.java    ← รับข้อมูลจาก Body (input)
  ArticleResponse.java   ← ส่งข้อมูลกลับ (output)
service/
  ArticleService.java
  ArticleServiceImpl.java
controller/
  ArticleController.java ← จุดสาธิตทั้งหมด
```

---

## 1. DTO — แยก Input/Output ออกจากกัน

**DTO (Data Transfer Object)** คือ class ที่ใช้รับ/ส่งข้อมูลผ่าน API โดยเฉพาะ

**ArticleRequest.java** — รับข้อมูลจาก client (Body)
```java
public class ArticleRequest {
    private String title;
    private String content;
    private String author;
    // getter/setter ...
}
```

**ArticleResponse.java** — ส่งข้อมูลกลับหา client
```java
public class ArticleResponse {
    private Long id;
    private String title;
    private String content;
    private String author;
    // constructor + getter ...
}
```

> ทำไมต้องแยก Request/Response?
> เพราะข้อมูลที่รับมาอาจไม่เท่ากับที่ส่งออกไป เช่น client ส่ง `title` มา แต่ server เพิ่ม `id` และ `createdAt` ให้ก่อนตอบกลับ

---

## 2. ResponseEntity — ควบคุม Status Code

`ResponseEntity<T>` คือ object ที่ครอบ response ทั้งหมด ทำให้เราควบคุม status code เองได้

```java
// 200 OK
ResponseEntity.ok(data)

// 201 Created
ResponseEntity.status(HttpStatus.CREATED).body(data)

// 204 No Content (ลบสำเร็จ ไม่มีข้อมูลส่งกลับ)
ResponseEntity.noContent().build()

// 404 Not Found
ResponseEntity.notFound().build()

// 404 พร้อม body
ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "not found"))
```

---

## 3. Dynamic Path — `@PathVariable`

ใช้เมื่อต้องการระบุ resource เฉพาะ เช่น บทความ id 5

```
GET /api/articles/5
                 ^ นี่คือ path variable
```

```java
@GetMapping("/{id}")
public ResponseEntity<ArticleResponse> getById(@PathVariable Long id) {
    return articleService.findById(id)
            .map(ResponseEntity::ok)            // ถ้าเจอ → 200
            .orElse(ResponseEntity.notFound().build()); // ไม่เจอ → 404
}
```

ทดสอบ:
```bash
curl http://localhost:8080/api/articles/1    # 200
curl http://localhost:8080/api/articles/999  # 404
```

---

## 4. Query String — `@RequestParam`

ใช้สำหรับ filter, search, pagination — ข้อมูลที่ optional

```
GET /api/articles?search=spring&page=1&size=10
                  ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
                  query string
```

```java
@GetMapping
public ResponseEntity<List<ArticleResponse>> getAll(
        @RequestParam(required = false) String search,   // optional
        @RequestParam(defaultValue = "1") int page,      // ถ้าไม่ส่งมา ใช้ 1
        @RequestParam(defaultValue = "10") int size) {   // ถ้าไม่ส่งมา ใช้ 10

    List<ArticleResponse> result = articleService.findAll(search);
    return ResponseEntity.ok(result);
}
```

ทดสอบ:
```bash
curl "http://localhost:8080/api/articles"                     # ดึงทั้งหมด
curl "http://localhost:8080/api/articles?search=spring"       # ค้นหาคำว่า spring
curl "http://localhost:8080/api/articles?search=java&page=2"  # ค้นหา + page
```

---

## 5. Request Header — `@RequestHeader`

Header คือ metadata ที่ส่งมาพร้อม request เช่น token, request id, content-type

```
GET /api/articles
X-Request-ID: abc-123   ← header
```

```java
@GetMapping
public ResponseEntity<List<ArticleResponse>> getAll(
        @RequestHeader(name = "X-Request-ID", required = false) String requestId) {

    System.out.println("Request-ID: " + requestId);
    // ...
}
```

ทดสอบ:
```bash
curl -H "X-Request-ID: abc-123" http://localhost:8080/api/articles
```

---

## 6. Request Body — `@RequestBody`

ใช้กับ POST และ PUT เพื่อรับข้อมูล JSON จาก client

```
POST /api/articles
Content-Type: application/json

{
  "title": "บทความใหม่",
  "content": "เนื้อหา...",
  "author": "Alice"
}
```

```java
@PostMapping
public ResponseEntity<ArticleResponse> create(@RequestBody ArticleRequest request) {
    ArticleResponse created = articleService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created); // 201
}
```

ทดสอบ:
```bash
curl -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -d '{"title":"บทความใหม่","content":"เนื้อหา","author":"Alice"}'
```

---

## 7. PUT — แก้ไขด้วย PathVariable + Body พร้อมกัน

```
PUT /api/articles/1
Content-Type: application/json

{ "title": "ชื่อใหม่", "content": "เนื้อหาใหม่", "author": "Alice" }
```

```java
@PutMapping("/{id}")
public ResponseEntity<ArticleResponse> update(
        @PathVariable Long id,           // id จาก URL
        @RequestBody ArticleRequest request) {  // ข้อมูลใหม่จาก body

    return articleService.update(id, request)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
}
```

---

## 8. DELETE — ลบด้วย PathVariable

```
DELETE /api/articles/1
```

```java
@DeleteMapping("/{id}")
public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
    boolean deleted = articleService.delete(id);
    if (deleted) {
        return ResponseEntity.noContent().build(); // 204 — ลบสำเร็จ ไม่มี body
    }
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("error", "Article not found with id: " + id));
}
```

---

## สรุปทุก endpoint ในบทนี้

| Method | URL | จุดสาธิต | Status |
|--------|-----|---------|--------|
| GET | `/api/articles` | `@RequestParam`, `@RequestHeader` | 200 |
| GET | `/api/articles/{id}` | `@PathVariable` | 200, 404 |
| POST | `/api/articles` | `@RequestBody` | 201 |
| PUT | `/api/articles/{id}` | `@PathVariable` + `@RequestBody` | 200, 404 |
| DELETE | `/api/articles/{id}` | `@PathVariable` | 204, 404 |

---

## ทดสอบทั้งหมดด้วย curl

```bash
# ดึงทั้งหมด
curl http://localhost:8080/api/articles

# ค้นหา
curl "http://localhost:8080/api/articles?search=spring"

# ดึงตาม id
curl http://localhost:8080/api/articles/1

# สร้างใหม่
curl -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -d '{"title":"บทความใหม่","content":"เนื้อหา","author":"Alice"}'

# แก้ไข
curl -X PUT http://localhost:8080/api/articles/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"ชื่อแก้ไข","content":"เนื้อหาใหม่","author":"Alice"}'

# ลบ
curl -X DELETE http://localhost:8080/api/articles/1
```

---

## บทถัดไป

➡ **DTO Validation + Exception Handling** — ตรวจสอบข้อมูลที่รับเข้ามา และจัดการ error message ให้เป็นระเบียบ
