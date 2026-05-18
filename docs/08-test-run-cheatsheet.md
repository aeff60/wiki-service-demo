# รัน Test & อ่านผลลัพธ์ — Cheat Sheet

---

## คำสั่งรัน Test

```bash
# รันทุก test ในโปรเจกต์
./mvnw test

# รันเฉพาะ class เดียว (Service Test)
./mvnw test -Dtest=ArticleServiceTest

# รันเฉพาะ class เดียว (Controller Test)
./mvnw test -Dtest=ArticleControllerTest

# รันเฉพาะ method เดียว
./mvnw test -Dtest=ArticleServiceTest#getArticles_shouldReturnAllArticles

# รันหลาย class พร้อมกัน
./mvnw test -Dtest="ArticleServiceTest,UserServiceTest,ArticleControllerTest"
```

---

## อ่านผลลัพธ์: ผ่านทั้งหมด ✅

```
[INFO] Running com.example.wiki_service.service.ArticleServiceTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0

[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

| ตัวเลข      | ความหมาย                                   |
|-------------|---------------------------------------------|
| `Tests run` | จำนวน test ที่รันทั้งหมด                   |
| `Failures`  | assertion ไม่ผ่าน (ค่าที่ได้ ≠ ที่คาดหวัง) |
| `Errors`    | โค้ด throw exception ที่ไม่ได้คาดไว้       |
| `Skipped`   | test ที่ใส่ `@Disabled` ไว้                 |

---

## อ่านผลลัพธ์: มี test ล้มเหลว ❌

```
[ERROR] Tests run: 6, Failures: 1, Errors: 0, Skipped: 0

[ERROR] ArticleServiceTest.getArticles_shouldReturnAllArticles
  org.opentest4j.AssertionFailedError:
  expected: <true> but was: <false>
    at ArticleServiceTest.java:22

[INFO] BUILD FAILURE
```

วิธีอ่าน:
1. ดูชื่อ test ที่ล้มเหลว — `getArticles_shouldReturnAllArticles`
2. ดู error message — `expected: <true> but was: <false>`
3. ดูเลขบรรทัด — `ArticleServiceTest.java:22`
4. ไปแก้โค้ดที่ service หรือแก้ test ให้ถูกต้อง

---

## Warning ที่เห็นบ่อย (ไม่ใช่ error)

```
WARNING: A Java agent has been loaded dynamically...
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

**ไม่ต้องสนใจครับ** — เป็าแค่ Mockito แจ้งเตือนเรื่อง Java เวอร์ชันใหม่
ถ้า `BUILD SUCCESS` แสดงว่า test ผ่านปกติ

---

## สรุป BUILD SUCCESS vs BUILD FAILURE

```
# ✅ ทุก test ผ่าน
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS

# ❌ มี test ล้มเหลว
[ERROR] Tests run: 9, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```
