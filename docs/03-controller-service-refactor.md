# แยก Controller และ Service Layer ใน Spring Boot

## ทำไมต้องแยก?

ถ้าเขียนโค้ดทุกอย่างไว้ใน Controller เดียว จะเกิดปัญหาเหล่านี้:

- **แก้ยาก** — หา logic ไม่เจอเพราะกองรวมกัน
- **ทดสอบยาก** — ต้อง mock HTTP request ทุกครั้งที่จะเทสต์ logic
- **นำกลับมาใช้ใหม่ไม่ได้** — ถ้า Controller อื่นต้องการ logic เดียวกัน ต้องก็อปโค้ด

แนวทางที่ดีคือแยกหน้าที่ออกจากกัน:

| Layer | หน้าที่ |
|-------|---------|
| **Controller** | รับ HTTP request → ส่งผลลัพธ์กลับ |
| **Service** | เก็บ business logic ทั้งหมด |

---

## โครงสร้างไฟล์ก่อนและหลัง

**ก่อน:**
```
controller/
  HelloController.java   ← มีทั้ง logic และ routing อยู่ที่นี่
```

**หลัง:**
```
controller/
  HelloController.java   ← รับ request แล้วเรียก Service
service/
  HelloService.java      ← interface กำหนด method ที่มี
  HelloServiceImpl.java  ← class จริงที่เขียน logic
```

---

## ขั้นตอนที่ 1 — สร้าง Interface ของ Service

สร้างไฟล์ `service/HelloService.java`

Interface คือ "สัญญา" ที่บอกว่า Service ต้องมี method อะไรบ้าง ยังไม่ต้องเขียน logic ตรงนี้

```java
package com.example.wiki_service.service;

import java.util.List;
import java.util.Map;

public interface HelloService {
    Map<String, String> getHello();
    Map<String, String> getHealth();
    Map<String, List<String>> getArticles();
    Map<String, String> getArticleById(String id);
}
```

---

## ขั้นตอนที่ 2 — สร้าง ServiceImpl (logic จริง)

สร้างไฟล์ `service/HelloServiceImpl.java`

Class นี้ `implements HelloService` หมายความว่าต้องเขียน method ครบทุกตัวที่ประกาศไว้ใน interface

ใส่ `@Service` เพื่อให้ Spring รู้ว่า class นี้เป็น Service Bean และจะจัดการ inject ให้อัตโนมัติ

```java
package com.example.wiki_service.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class HelloServiceImpl implements HelloService {

    @Override
    public Map<String, String> getHello() {
        return Map.of("message", "Spring Boot is running!");
    }

    @Override
    public Map<String, String> getHealth() {
        return Map.of("status", "OK");
    }

    @Override
    public Map<String, List<String>> getArticles() {
        return Map.of("articles", List.of("Article 1", "Article 2", "Article 3"));
    }

    @Override
    public Map<String, String> getArticleById(String id) {
        return Map.of(
                "id", id,
                "title", "Article " + id,
                "content", "This is the content of Article " + id + "."
        );
    }
}
```

---

## ขั้นตอนที่ 3 — แก้ Controller ให้เรียกใช้ Service

แก้ไขไฟล์ `controller/HelloController.java`

แทนที่จะเขียน logic เองใน Controller ให้ประกาศตัวแปร `HelloService` และรับเข้ามาผ่าน **constructor injection**

```java
package com.example.wiki_service.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.wiki_service.service.HelloService;

@RestController
@RequestMapping("/api")
public class HelloController {

    private final HelloService helloService;

    // Spring จะ inject HelloServiceImpl เข้ามาให้อัตโนมัติตรงนี้
    public HelloController(HelloService helloService) {
        this.helloService = helloService;
    }

    @GetMapping("/hello")
    public Map<String, String> hello() {
        return helloService.getHello();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return helloService.getHealth();
    }

    @GetMapping("/articles")
    public Map<String, List<String>> getArticles() {
        return helloService.getArticles();
    }

    @GetMapping("/articles/{id}")
    public Map<String, String> getArticleById(@PathVariable String id) {
        return helloService.getArticleById(id);
    }
}
```

> **ทำไมใช้ constructor injection?**
> ดีกว่า `@Autowired` บน field เพราะ:
> - ทดสอบง่ายกว่า — ส่ง mock เข้ามาทาง constructor ได้เลย
> - ป้องกัน null ได้ดีกว่า — ถ้าไม่มี dependency จะ error ตอน start ทันที

---

## สรุปภาพรวม

```
HTTP Request
    ↓
HelloController        ← รับ request / ตอบ response
    ↓ เรียก
HelloService           ← interface (กำหนดสัญญา)
    ↓ implement โดย
HelloServiceImpl       ← logic จริงอยู่ที่นี่
```

ต่อไปถ้าอยากเปลี่ยน logic เช่น ดึงข้อมูลจาก database แทน hardcode แค่แก้ที่ `HelloServiceImpl` เดียว โดยไม่ต้องแตะ Controller เลย
