# วิธีติดตั้ง PostgreSQL บน Windows (ไม่ใช้ Docker)

## ขั้นตอนที่ 1 — ดาวน์โหลด PostgreSQL

1. เปิด [https://www.postgresql.org/download/windows](https://www.postgresql.org/download/windows)
2. คลิก **Download the installer** (EDB installer)
3. เลือก version ล่าสุด (เช่น 16.x) → Windows x86-64
4. ดาวน์โหลดและรันไฟล์ `.exe`

---

## ขั้นตอนที่ 2 — ติดตั้ง

ในขั้นตอน installer:

| หน้า | ค่าที่ต้องใส่ |
|------|-------------|
| Select Components | ติ๊ก **PostgreSQL Server** + **pgAdmin 4** + **Command Line Tools** |
| Data Directory | ปล่อยค่า default |
| Password | ใส่ `secret` (ต้องตรงกับ `application.properties`) |
| Port | `5432` (default) |
| Locale | ปล่อยค่า default |

> ⚠️ จำ password ไว้ด้วย — ใช้กับ user `postgres`

---

## ขั้นตอนที่ 3 — สร้าง Database

หลังติดตั้งเสร็จ เปิด **pgAdmin 4** (หาได้ใน Start Menu):

1. เปิด pgAdmin 4
2. Login ด้วย password ที่ตั้งไว้
3. ใน sidebar → คลิกขวา **Databases** → **Create** → **Database...**
4. ใส่ชื่อ: `wiki_db`
5. คลิก **Save**

### หรือใช้ Command Line

เปิด PowerShell แล้วรัน:

```powershell
# เพิ่ม psql ใน PATH (path อาจต่างกันตาม version)
$env:PATH += ";C:\Program Files\PostgreSQL\16\bin"

# สร้าง database
psql -U postgres -c "CREATE DATABASE wiki_db;"
```

ระบบจะถามรหัสผ่าน → ใส่ `secret`

---

## ขั้นตอนที่ 4 — ตรวจสอบว่า PostgreSQL รันอยู่

```powershell
# เช็ค service
Get-Service -Name postgresql*

# ถ้า Status = Running แสดงว่าพร้อมแล้ว
# ถ้า Status = Stopped ให้ start ด้วย:
Start-Service -Name postgresql*
```

---

## ขั้นตอนที่ 5 — อัปเดต application.properties (ถ้าตั้ง password ต่างกัน)

ถ้าตั้ง password ไม่ใช่ `secret` ให้แก้ไฟล์:

```
src/main/resources/application.properties
```

```properties
spring.datasource.password=รหัสผ่านที่ตั้งไว้
```

---

## ขั้นตอนที่ 6 — Run App

```powershell
.\mvnw spring-boot:run
```

App จะ:
1. เชื่อมต่อ PostgreSQL ที่ `localhost:5432/wiki_db`
2. Hibernate สร้าง table อัตโนมัติ (`ddl-auto=update`)
3. เปิด port 8080

---

## สรุปสิ่งที่ต้องมีก่อน Run

| สิ่ง | วิธีตรวจสอบ |
|-----|------------|
| PostgreSQL ติดตั้งแล้ว | `psql --version` ใน PowerShell |
| PostgreSQL service รันอยู่ | `Get-Service postgresql*` → Running |
| Database `wiki_db` มีอยู่ | pgAdmin หรือ `psql -U postgres -l` |
| Password ตรงกับ `application.properties` | ดูที่ `spring.datasource.password` |
