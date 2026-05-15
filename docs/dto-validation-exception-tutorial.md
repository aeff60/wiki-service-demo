# DTO + Validation + Exception Handling

## ปัญหาที่แก้ในบทนี้

ถ้าไม่มี validation และ exception handling สิ่งที่จะเกิดขึ้น:

```json
// client ส่ง title ว่างมา → server บันทึกข้อมูลขยะลงไปเฉยๆ
POST /api/articles
{ "title": "", "content": "", "author": "" }

// client ขอ id ที่ไม่มี → Spring ตอบ error แบบยาวๆ น่าเกลียด
GET /api/articles/999
→ 500 Internal Server Error พร้อม stack trace ยาว 50 บรรทัด
```

เป้าหมายของบทนี้คือทำให้ error ออกมาสวยงามและมีความหมาย:

```json
// validation fail → 400
{ "status": 400, "message": "ข้อมูลไม่ถูกต้อง", "errors": ["title: title ห้ามว่าง"] }

// หา id ไม่เจอ → 404
{ "status": 404, "message": "ไม่พบบทความ id: 999", "errors": [] }
```

---

## โครงสร้างไฟล์ที่เพิ่มในบทนี้

```
dto/
  ArticleRequest.java      ← เพิ่ม @NotBlank, @Size
  ArticleResponse.java     ← ส่งข้อมูลกลับ (ไม่เปลี่ยน)
  ErrorResponse.java       ← รูปแบบ error มาตรฐาน (ใหม่)
exception/
  ArticleNotFoundException.java   ← custom exception (ใหม่)
  GlobalExceptionHandler.java     ← จับ exception ทั้งหมด (ใหม่)
controller/
  ArticleController.java   ← เพิ่ม @Valid
```

---

## ขั้นตอนที่ 1 — เพิ่ม dependency ใน pom.xml

Validation ไม่ได้มาพร้อม Spring Boot ต้องเพิ่มเอง:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

---

## ขั้นตอนที่ 2 — DTO คืออะไร และทำไมต้องใช้

**DTO (Data Transfer Object)** คือ class ที่ใช้รับ/ส่งข้อมูลผ่าน API โดยเฉพาะ แยกเป็น 2 ตัว:

| ไฟล์ | หน้าที่ |
|------|---------|
| `ArticleRequest` | รับข้อมูลจาก client (input) |
| `ArticleResponse` | ส่งข้อมูลกลับหา client (output) |

ทำไมต้องแยก? เพราะสิ่งที่รับมาไม่เท่ากับสิ่งที่ส่งออก เช่น client ส่ง `title, content, author` มา แต่ server เพิ่ม `id` ให้ก่อนตอบกลับ

---

## ขั้นตอนที่ 3 — Validation annotations ใน ArticleRequest

ใส่ annotation บน field เพื่อกำหนดกฎของข้อมูล:

```java
public class ArticleRequest {

    @NotBlank(message = "title ห้ามว่าง")
    @Size(min = 3, max = 100, message = "title ต้องมี 3-100 ตัวอักษร")
    private String title;

    @NotBlank(message = "content ห้ามว่าง")
    private String content;

    @NotBlank(message = "author ห้ามว่าง")
    private String author;

    // getter/setter ...
}
```

**Annotation ที่ใช้บ่อย:**

| Annotation | ความหมาย |
|------------|---------|
| `@NotBlank` | ห้ามว่าง ห้ามเป็น null และ whitespace |
| `@NotNull` | ห้ามเป็น null (แต่ "" ได้) |
| `@Size(min, max)` | จำกัดความยาว String หรือ Collection |
| `@Min(n)` / `@Max(n)` | จำกัดตัวเลข |
| `@Email` | ต้องเป็นรูปแบบ email |
| `@Pattern(regexp)` | ต้อง match regex |

---

## ขั้นตอนที่ 4 — ใช้ `@Valid` ใน Controller

แค่ใส่ `@Valid` หน้า `@RequestBody` — Spring จะตรวจสอบให้อัตโนมัติก่อนเข้า method เลย

```java
@PostMapping
public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest request) {
    // ถ้า request ไม่ผ่าน validation จะไม่เข้ามาถึงบรรทัดนี้เลย
    // Spring จะโยน MethodArgumentNotValidException ออกไปอัตโนมัติ
    ArticleResponse created = new ArticleResponse(...);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

> ถ้าไม่ใส่ `@Valid` — annotation พวก `@NotBlank` จะไม่ทำงานเลย

---

## ขั้นตอนที่ 5 — Custom Exception

แทนที่จะ return `404` ตรงๆ ใน controller ทุกที่ ให้โยน exception ออกมาแทน แล้วจัดการที่เดียว

```java
// exception/ArticleNotFoundException.java
public class ArticleNotFoundException extends RuntimeException {
    public ArticleNotFoundException(int id) {
        super("ไม่พบบทความ id: " + id);
    }
}
```

ใน Controller โยนแทน return:

```java
@GetMapping("/{id}")
public ResponseEntity<ArticleResponse> getById(@PathVariable int id) {
    return articles.stream()
            .filter(a -> a.getId() == id)
            .findFirst()
            .map(ResponseEntity::ok)
            .orElseThrow(() -> new ArticleNotFoundException(id)); // โยนออกไป
}
```

---

## ขั้นตอนที่ 6 — ErrorResponse DTO

กำหนดรูปแบบ error ที่ส่งกลับให้เป็นมาตรฐานเดียวกันทั้ง API:

```java
// dto/ErrorResponse.java
public class ErrorResponse {
    private int status;          // HTTP status code
    private String message;      // ข้อความอธิบาย
    private List<String> errors; // รายละเอียด (ใช้กับ validation)
    private LocalDateTime timestamp;
    // constructor + getter ...
}
```

ผลลัพธ์ที่ client จะได้รับ:

```json
{
  "status": 400,
  "message": "ข้อมูลไม่ถูกต้อง",
  "errors": [
    "title: title ห้ามว่าง",
    "content: content ห้ามว่าง"
  ],
  "timestamp": "2026-05-14T10:30:00"
}
```

---

## ขั้นตอนที่ 7 — GlobalExceptionHandler

`@RestControllerAdvice` คือ class พิเศษที่คอย "ดักจับ" exception จาก Controller ทุกตัวในโปรเจกต์ แล้วแปลงเป็น response ที่สวยงาม

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ดักจับ: validation ไม่ผ่าน (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationError(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();

        ErrorResponse response = new ErrorResponse(400, "ข้อมูลไม่ถูกต้อง", errors);
        return ResponseEntity.badRequest().body(response); // 400
    }

    // ดักจับ: หา article ไม่เจอ
    @ExceptionHandler(ArticleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ArticleNotFoundException ex) {
        ErrorResponse response = new ErrorResponse(404, ex.getMessage(), List.of());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response); // 404
    }

    // ดักจับ: error อื่นๆ ที่ไม่คาดคิด
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        ErrorResponse response = new ErrorResponse(500, "เกิดข้อผิดพลาดภายในระบบ", List.of());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response); // 500
    }
}
```

---

## ภาพรวม flow เมื่อเกิด error

```
POST /api/articles  { "title": "" }
         ↓
   ArticleController
   @Valid ตรวจสอบ ArticleRequest
         ↓ validation ไม่ผ่าน
   MethodArgumentNotValidException โยนออกมา
         ↓
   GlobalExceptionHandler.handleValidationError()
         ↓
   ตอบกลับ 400 + ErrorResponse JSON
```

```
GET /api/articles/999
         ↓
   ArticleController.getById(999)
   หา id ไม่เจอ → throw new ArticleNotFoundException(999)
         ↓
   GlobalExceptionHandler.handleNotFound()
         ↓
   ตอบกลับ 404 + ErrorResponse JSON
```

---

## ทดสอบด้วย curl

```bash
# Validation fail — title ว่าง → 400
curl -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -d '{"title":"","content":"","author":""}'

# title สั้นเกิน → 400
curl -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -d '{"title":"Hi","content":"เนื้อหา","author":"Alice"}'

# ข้อมูลถูกต้อง → 201
curl -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -d '{"title":"บทความใหม่","content":"เนื้อหา","author":"Alice"}'

# หา id ที่ไม่มี → 404
curl http://localhost:8080/api/articles/999
```

---

## สรุป

| สิ่งที่เพิ่ม | หน้าที่ |
|-------------|---------|
| `@NotBlank`, `@Size` บน DTO | กำหนดกฎข้อมูล |
| `@Valid` บน Controller | เปิดใช้งาน validation |
| `ArticleNotFoundException` | custom exception แทนการ return 404 ตรงๆ |
| `ErrorResponse` | รูปแบบ error มาตรฐาน |
| `GlobalExceptionHandler` | จัดการ error ทุกประเภทที่จุดเดียว |

> หลักการ: **Controller ไม่ควรรู้เรื่อง error format** — แค่โยน exception ออกมา แล้ว `GlobalExceptionHandler` จะจัดการทั้งหมดเอง
