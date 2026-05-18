# ResponseEntity 

`ResponseEntity<T>` ใช้เพื่อควบคุม HTTP Response ทั้งหมด ได้แก่ **status code**, **headers**, และ **body**

---

## รูปแบบพื้นฐาน

```java
ResponseEntity<T> response = ResponseEntity
    .status(HttpStatus.OK)
    .body(data);
```

---

## Status Codes ที่ใช้บ่อย

| Shorthand Method                        | Status Code    | ความหมาย                              |
|-----------------------------------------|----------------|---------------------------------------|
| `ResponseEntity.ok(body)`               | 200 OK         | สำเร็จ พร้อม body                     |
| `ResponseEntity.ok().build()`           | 200 OK         | สำเร็จ ไม่มี body                    |
| `ResponseEntity.created(uri).build()`   | 201 Created    | สร้าง resource ใหม่สำเร็จ            |
| `ResponseEntity.noContent().build()`    | 204 No Content | สำเร็จ ไม่มี body (เหมาะกับ DELETE)  |
| `ResponseEntity.badRequest().body(...)` | 400 Bad Request| ข้อมูลที่ส่งมาไม่ถูกต้อง             |
| `ResponseEntity.notFound().build()`     | 404 Not Found  | ไม่พบ resource                        |
| `ResponseEntity.status(HttpStatus.XXX).body(...)` | any  | กำหนด status เองแบบ explicit         |

---

## ตัวอย่างการใช้งาน

### 200 OK
```java
@GetMapping("/articles/{id}")
public ResponseEntity<String> getArticle(@PathVariable int id) {
    return ResponseEntity.ok("{\"id\": " + id + "}");
}
```

### 201 Created
```java
@PostMapping("/createArticle")
public ResponseEntity<String> createArticle(@RequestBody Article article) {
    String message = "Article '" + article.getTitle() + "' created!";
    return ResponseEntity.status(HttpStatus.CREATED)
            .body("{\"message\": \"" + message + "\"}");
}
```

### 204 No Content (DELETE)
```java
@DeleteMapping("/articles/{id}")
public ResponseEntity<Void> deleteArticle(@PathVariable int id) {
    // ลบออกจาก DB ...
    return ResponseEntity.noContent().build();
}
```

### 400 Bad Request
```java
@PostMapping("/register")
public ResponseEntity<String> register(@RequestParam String username) {
    if (username.isBlank()) {
        return ResponseEntity.badRequest().body("{\"error\": \"Username is required\"}");
    }
    return ResponseEntity.ok("{\"message\": \"Registered!\"}");
}
```

### 404 Not Found
```java
@GetMapping("/articles/{id}")
public ResponseEntity<String> getArticle(@PathVariable int id) {
    if (id <= 0) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok("{\"id\": " + id + "}");
}
```

---

## เพิ่ม Custom Header

```java
return ResponseEntity.ok()
        .header("X-Custom-Header", "value")
        .body(data);
```

---

## เปรียบเทียบ: `return String` vs `ResponseEntity`

|                   | `return "..."`       | `ResponseEntity`  |
|-------------------|----------------------|-------------------|
| กำหนด status code | ไม่ได้ (200 เสมอ)    | ได้               |
| กำหนด headers     | ไม่ได้               | ได้               |
| ความยืดหยุ่น      | น้อย                 | มาก               |
| เหมาะกับ          | ตัวอย่าง/เรียนรู้    | Production        |
