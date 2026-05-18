# ResponseEntity Tutorial — Step by Step

---

## Step 1: ทำไมถึงต้องใช้ ResponseEntity?

ลองดู method แบบเดิมก่อน:

```java
@GetMapping("/articles")
public String getArticles() {
    return "{\"articles\": []}";
}
```

ปัญหาคือ Spring จะ return **200 OK ทุกครั้งเสมอ** ไม่ว่าจะเกิดอะไรขึ้น  
เราควบคุม status code ไม่ได้เลย

`ResponseEntity` แก้ปัญหานี้ได้ — เราสามารถกำหนด **status + header + body** ได้เอง

---

## Step 2: เปลี่ยน return type เป็น ResponseEntity

**ก่อน:**
```java
public String getArticles() {
    return "{\"articles\": []}";
}
```

**หลัง:**
```java
public ResponseEntity<String> getArticles() {
    return ResponseEntity.ok("{\"articles\": []}");
}
```

`ResponseEntity.ok(body)` = status 200 + body ที่ใส่เข้าไป

> อย่าลืม import:
> ```java
> import org.springframework.http.ResponseEntity;
> ```

---

## Step 3: ใช้กับ POST — return 201 Created

เมื่อสร้าง resource ใหม่สำเร็จ ควร return **201** ไม่ใช่ 200

```java
@PostMapping("/createArticle")
public ResponseEntity<String> createArticle(@RequestBody Article article) {
    String message = "Article '" + article.getTitle() + "' created!";
    return ResponseEntity.status(HttpStatus.CREATED)
            .body("{\"message\": \"" + message + "\"}");
}
```

> อย่าลืม import:
> ```java
> import org.springframework.http.HttpStatus;
> ```

---

## Step 4: ใช้กับ DELETE — return 204 No Content

เมื่อลบสำเร็จ ไม่จำเป็นต้องส่ง body กลับ ใช้ **204**

```java
@DeleteMapping("/deleteArticle")
public ResponseEntity<Void> deleteArticle(@RequestParam int id) {
    // ลบออกจาก DB ...
    return ResponseEntity.noContent().build();
}
```

- `<Void>` บอกว่า body เป็นค่าว่าง
- `.build()` ใช้เมื่อไม่มี body

---

## Step 5: จัดการ Error — return 400 และ 404

```java
@GetMapping("/articles/search")
public ResponseEntity<String> searchArticles(@RequestParam String title) {
    // validation
    if (title.isBlank()) {
        return ResponseEntity.badRequest()
                .body("{\"error\": \"Title must not be empty\"}");
    }

    // ถ้าไม่เจอผลลัพธ์
    boolean found = false; // สมมติว่าไม่เจอ
    if (!found) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok("{\"articles\": [\"Result for '" + title + "'\"]}");
}
```

ลำดับที่ควรเช็ค:
1. **400** — input ไม่ถูกต้อง
2. **404** — หาไม่เจอ
3. **200** — สำเร็จ

---

## Step 6: เพิ่ม Custom Header (Optional)

บางครั้งต้องการส่ง header กลับไปด้วย เช่น บอก location ของ resource ที่เพิ่งสร้าง

```java
@PostMapping("/createArticle")
public ResponseEntity<String> createArticle(@RequestBody Article article) {
    return ResponseEntity.status(HttpStatus.CREATED)
            .header("X-Article-Title", article.getTitle())
            .body("{\"message\": \"Created!\"}");
}
```

---

## สรุป Pattern ที่ควรจำ

| สถานการณ์       | Code                                                   |
|-----------------|--------------------------------------------------------|
| ดึงข้อมูลสำเร็จ | `ResponseEntity.ok(body)`                              |
| สร้างสำเร็จ     | `ResponseEntity.status(HttpStatus.CREATED).body(body)` |
| ลบสำเร็จ        | `ResponseEntity.noContent().build()`                   |
| input ผิด       | `ResponseEntity.badRequest().body(errorMsg)`           |
| หาไม่เจอ        | `ResponseEntity.notFound().build()`                    |
