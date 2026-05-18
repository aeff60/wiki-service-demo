# 15 — Auth First Run Guide

หลังสร้าง `wiki_db` เสร็จแล้ว ทำตามขั้นตอนนี้เพื่อทดสอบ Register / Login

---

## 1. รัน Spring Boot App

เปิด terminal ที่โฟลเดอร์ `wiki-service` แล้วรัน:

```powershell
.\mvnw spring-boot:run
```

รอจนเห็น log ประมาณนี้ → แปลว่าพร้อมแล้ว:

```
Started WikiServiceApplication in X.XXX seconds
```

> Hibernate จะสร้างตาราง `users`, `spaces`, `pages`, ... ใน `wiki_db` อัตโนมัติ (ddl-auto=update)

> **⚠️ ถ้าเคยรัน app แล้วก่อนหน้านี้** (ตาราง `users` ถูกสร้างด้วย `password_hash varchar(60)` เก่า) ต้องรัน SQL นี้ใน pgAdmin หรือ psql ก่อน:
>
> ```sql
> ALTER TABLE users ALTER COLUMN password_hash TYPE varchar(255);
> ```
>
> จากนั้น restart app ได้เลย (Hibernate จะไม่ shrink column ที่ขยายแล้ว)

---

## 2. เปิด Swagger UI

ไปที่ browser แล้วเปิด:

```
http://localhost:8080/swagger-ui/index.html
```

จะเห็น group **Auth** มี 2 endpoint:
- `POST /api/auth/register`
- `POST /api/auth/login`

---

## 3. ทดสอบ Register

**Request Body:**

```json
{
  "email": "alice@example.com",
  "displayName": "Alice",
  "password": "P@ssw0rd!"
}
```

**Response 201 Created:**

```json
{
  "id": 1,
  "email": "alice@example.com",
  "displayName": "Alice",
  "role": "VIEWER",
  "message": "ลงทะเบียนสำเร็จ"
}
```

---

## 4. ทดสอบ Login

**Request Body:**

```json
{
  "email": "alice@example.com",
  "password": "P@ssw0rd!"
}
```

**Response 200 OK:**

```json
{
  "id": 1,
  "email": "alice@example.com",
  "displayName": "Alice",
  "role": "VIEWER",
  "message": "เข้าสู่ระบบสำเร็จ"
}
```

---

## 5. Error Cases

| สถานการณ์ | Status | Message |
|-----------|--------|---------|
| สมัครซ้ำ (email เดิม) | 409 | "อีเมล 'alice@example.com' ถูกใช้งานแล้ว" |
| password ผิด | 401 | "อีเมลหรือรหัสผ่านไม่ถูกต้อง" |
| email ไม่มีในระบบ | 401 | "อีเมลหรือรหัสผ่านไม่ถูกต้อง" |
| email format ผิด / field ว่าง | 400 | list of validation errors |

---

## 6. ทดสอบด้วย curl (ทางเลือก)

```powershell
# Register
curl -X POST http://localhost:8080/api/auth/register `
  -H "Content-Type: application/json" `
  -d '{"email":"alice@example.com","displayName":"Alice","password":"P@ssw0rd!"}'

# Login
curl -X POST http://localhost:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{"email":"alice@example.com","password":"P@ssw0rd!"}'
```

---

## สรุป Flow

```
สร้าง wiki_db → .\mvnw spring-boot:run → Hibernate สร้างตาราง → เปิด Swagger → ทดสอบ Register → ทดสอบ Login
```

รหัสผ่านถูกเข้ารหัสด้วย **argon2id** ก่อนบันทึกลง DB ทุกครั้ง (ไม่มี plain text ใน DB เลย)
