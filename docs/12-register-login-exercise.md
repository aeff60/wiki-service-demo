# โจทย์: Register & Login (In-Memory)

สร้างระบบ register และ login อย่างง่าย โดยเก็บข้อมูล user ไว้ใน memory (ไม่ใช้ database)

---

## โครงสร้างไฟล์ที่ต้องสร้าง

```
controller/
  AuthController.java       ← รับ HTTP request
model/
  User.java                 ← เก็บข้อมูล username + password
service/
  AuthService.java          ← logic การ register และ login
```

---

## Step 1: สร้าง User model

สร้างไฟล์ `model/User.java`

```java
package com.example.wiki_service.model;

public class User {
    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // getters
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}
```

---

## Step 2: สร้าง AuthService

สร้างไฟล์ `service/AuthService.java`

โจทย์: เติม logic ใน `register()` และ `login()` ให้ครบ

```java
package com.example.wiki_service.service;

import com.example.wiki_service.model.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    // เก็บ user ไว้ใน memory: key = username, value = User
    private final Map<String, User> users = new HashMap<>();

    /**
     * โจทย์ข้อ 1: เติม logic register
     * - ถ้า username ซ้ำ → return false
     * - ถ้าไม่ซ้ำ → บันทึกลง map แล้ว return true
     */
    public boolean register(String username, String password) {
        // TODO: เขียน logic ที่นี่
        return false;
    }

    /**
     * โจทย์ข้อ 2: เติม logic login
     * - ถ้าไม่มี username นั้นอยู่ → return false
     * - ถ้า password ไม่ตรง → return false
     * - ถ้าถูกทั้งคู่ → return true
     */
    public boolean login(String username, String password) {
        // TODO: เขียน logic ที่นี่
        return false;
    }
}
```

---

## Step 3: สร้าง AuthController

สร้างไฟล์ `controller/AuthController.java`

โจทย์: เติม response ให้ถูก status code

```java
package com.example.wiki_service.controller;

import com.example.wiki_service.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * โจทย์ข้อ 3: POST /api/auth/register
     * - register สำเร็จ → ควร return status อะไร? พร้อม message
     * - username ซ้ำ   → ควร return status อะไร? พร้อม error message
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestParam String username,
            @RequestParam String password) {

        boolean success = authService.register(username, password);

        if (success) {
            // TODO: return ResponseEntity ที่เหมาะสม
        }
        // TODO: return ResponseEntity ที่เหมาะสม
        return null;
    }

    /**
     * โจทย์ข้อ 4: POST /api/auth/login
     * - login สำเร็จ  → ควร return status อะไร? พร้อม message
     * - login ไม่สำเร็จ → ควร return status อะไร? พร้อม error message
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestParam String username,
            @RequestParam String password) {

        boolean success = authService.login(username, password);

        // TODO: return ResponseEntity ที่เหมาะสม
        return null;
    }
}
```

---

## เฉลย (เปิดดูหลังลองทำแล้ว)

<details>
<summary>คลิกเพื่อดูเฉลย AuthService</summary>

```java
public boolean register(String username, String password) {
    if (users.containsKey(username)) {
        return false; // username ซ้ำ
    }
    users.put(username, new User(username, password));
    return true;
}

public boolean login(String username, String password) {
    User user = users.get(username);
    if (user == null) {
        return false; // ไม่มี user นี้
    }
    return user.getPassword().equals(password);
}
```

</details>

<details>
<summary>คลิกเพื่อดูเฉลย AuthController</summary>

```java
@PostMapping("/register")
public ResponseEntity<String> register(
        @RequestParam String username,
        @RequestParam String password) {

    boolean success = authService.register(username, password);

    if (success) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("{\"message\": \"User '" + username + "' registered!\"}");
    }
    return ResponseEntity.status(HttpStatus.CONFLICT)
            .body("{\"error\": \"Username '" + username + "' already exists\"}");
}

@PostMapping("/login")
public ResponseEntity<String> login(
        @RequestParam String username,
        @RequestParam String password) {

    boolean success = authService.login(username, password);

    if (success) {
        return ResponseEntity.ok("{\"message\": \"Welcome, " + username + "!\"}");
    }
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body("{\"error\": \"Invalid username or password\"}");
}
```

> อย่าลืม import `HttpStatus`

</details>

---

## ทดสอบด้วย curl

```bash
# Register
curl -X POST "http://localhost:8080/api/auth/register?username=john&password=1234"

# Register ซ้ำ (ควรได้ 409)
curl -X POST "http://localhost:8080/api/auth/register?username=john&password=1234"

# Login สำเร็จ
curl -X POST "http://localhost:8080/api/auth/login?username=john&password=1234"

# Login ผิด password (ควรได้ 401)
curl -X POST "http://localhost:8080/api/auth/login?username=john&password=wrong"
```

---

## Status Codes ที่ใช้ในโจทย์นี้

| สถานการณ์          | Status Code        |
|--------------------|--------------------|
| Register สำเร็จ    | 201 Created        |
| Username ซ้ำ       | 409 Conflict       |
| Login สำเร็จ       | 200 OK             |
| Password ผิด       | 401 Unauthorized   |
