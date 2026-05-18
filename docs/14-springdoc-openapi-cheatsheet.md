# SpringDoc OpenAPI

SpringDoc OpenAPI คือ library ที่สร้าง API documentation อัตโนมัติจาก code  
เปิด URL เดียวแล้วเห็น endpoint ทั้งหมด — ทดสอบได้เลยจาก browser

---

## ขั้นตอนที่ 1 — เพิ่ม dependency ใน pom.xml

```xml
    <dependency>
      <groupId>org.springdoc</groupId>
      <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
      <version>3.0.3</version>
    </dependency>
```

> ใช้ **3.0.3** กับ Spring Boot 4.x — version 2.x ไม่รองรับ Spring Boot 4 (runtime error)  
> ไม่ต้องตั้งค่าอะไรเพิ่ม — แค่เพิ่ม dependency แล้ว run ได้เลย

---

## เข้าถึง Swagger UI

หลัง run แอป เปิด browser ไปที่:

| URL | ใช้ทำอะไร |
|-----|-----------|
| `http://localhost:8080/swagger-ui.html` | หน้า UI ทดสอบ API |
| `http://localhost:8080/v3/api-docs` | ข้อมูล JSON แบบ raw (OpenAPI spec) |

---

## Annotation หลัก

### ระดับ Controller / Class

| Annotation | ใช้ที่ไหน | ความหมาย |
|------------|-----------|----------|
| `@Tag(name, description)` | Class | ตั้งชื่อกลุ่ม API ใน Swagger UI |
| `@Hidden` | Class / Method | ซ่อน endpoint นั้นออกจาก docs |

### ระดับ Method / Endpoint

| Annotation | ความหมาย |
|------------|----------|
| `@Operation(summary, description)` | อธิบาย endpoint |
| `@ApiResponse(responseCode, description)` | อธิบาย response แต่ละ status code |
| `@ApiResponses({...})` | ใส่หลาย response พร้อมกัน |

### ระดับ DTO / Field

| Annotation | ความหมาย |
|------------|----------|
| `@Schema(description, example)` | อธิบาย field และใส่ตัวอย่าง |

---

## ตัวอย่างโค้ด

### Controller — ใส่ @Tag และ @Operation

จาก `ArticleController.java` ในโปรเจกต์นี้:

```java
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api")
@Tag(name = "Articles", description = "จัดการบทความ")
public class ArticleController {

    @Operation(summary = "ดึงบทความทั้งหมด")
    @GetMapping("/articles")
    public String getArticles() { ... }

    @Operation(summary = "ดึงบทความตาม id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "พบบทความ"),
        @ApiResponse(responseCode = "404", description = "ไม่พบบทความ")
    })
    @GetMapping("/articles/{id}")
    public String getArticleById(@PathVariable int id) { ... }

    @Operation(summary = "ค้นหาบทความตามชื่อ")
    @GetMapping("/articles/search")
    public String searchArticles(@RequestParam String title) { ... }

    @Operation(summary = "แก้ไขชื่อบทความ")
    @ApiResponse(responseCode = "200", description = "แก้ไขสำเร็จ")
    @PutMapping("/updateArticle")
    public String updateArticle(@RequestParam int id, @RequestParam String title) { ... }

    @Hidden  // ← ซ่อน endpoint นี้จาก Swagger UI
    @Operation(summary = "ลบบทความตาม id")
    @DeleteMapping("/deleteArticle")
    public String deleteArticle(@RequestParam int id) { ... }

    @Operation(summary = "สร้างบทความใหม่")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "สร้างสำเร็จ"),
        @ApiResponse(responseCode = "400", description = "ข้อมูลไม่ถูกต้อง")
    })
    @PostMapping("/createArticle")
    public ResponseEntity<ArticleResponse> createArticle(@Valid @RequestBody ArticleRequest request) { ... }
}
```

### DTO — ใส่ @Schema บน field

จาก `ArticleRequest.java` ในโปรเจกต์นี้:

```java
import io.swagger.v3.oas.annotations.media.Schema;

public class ArticleRequest {

    @Schema(description = "ชื่อบทความ", example = "Spring Boot คืออะไร")
    @NotBlank(message = "title ห้ามว่าง")
    @Size(min = 3, max = 100, message = "title ต้องมี 3-100 ตัวอักษร")
    private String title;

    @Schema(description = "เนื้อหาบทความ", example = "Spring Boot คือ framework สำหรับสร้าง Java web application...")
    @NotBlank(message = "content ห้ามว่าง")
    private String content;
}
```

---

## ตั้งค่า API Info (ชื่อโปรเจกต์ / version)

### วิธีที่ 1 — ใช้ @Bean ใน OpenApiConfig (ยังไม่รองรับใน Spring Boot 4.0.6)

```java
// config/OpenApiConfig.java
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Wiki Service API")
                        .version("1.0")
                        .description("API สำหรับจัดการบทความและผู้ใช้"));
    }
}
```

> ⚠️ ใน Spring Boot 4.0.6 + springdoc 3.0.3 พบปัญหา class resolution กับ `io.swagger.v3.oas.models.info.Info`  
> ถ้า compile error ให้ใช้วิธีที่ 2 แทน

### วิธีที่ 2 — ใช้ application.properties (ใช้งานได้จริงในโปรเจกต์นี้)

```properties
# เรียงลำดับ endpoint ตาม HTTP method
springdoc.swagger-ui.operations-sorter=method

# เปลี่ยน path ของ swagger ui (optional)
springdoc.swagger-ui.path=/docs

# เปลี่ยน path ของ api-docs (optional)
springdoc.api-docs.path=/api-docs
```

> ⚠️ **ห้ามใส่** `springdoc.api-docs.version=1.0` — ค่าที่รับได้คือ enum เท่านั้น (`OPENAPI_3_0` หรือ `OPENAPI_3_1`)

---

## โครงสร้างไฟล์ที่เพิ่ม

```
config/
  OpenApiConfig.java       ← ไว้สำหรับ custom config (optional)
controller/
  ArticleController.java   ← เพิ่ม @Tag, @Operation, @ApiResponse, @Hidden
dto/
  ArticleRequest.java      ← เพิ่ม @Schema บน field
  ArticleResponse.java     ← เพิ่ม @Schema บน field
```

---

## สรุป

| สิ่งที่ใส่ | หน้าที่ |
|-----------|---------|
| `@Tag` บน Controller | จัดกลุ่ม endpoint ใน Swagger UI |
| `@Operation` บน method | อธิบาย endpoint |
| `@ApiResponse` บน method | อธิบาย response แต่ละ status |
| `@ApiResponses` บน method | ใส่หลาย response พร้อมกัน |
| `@Hidden` บน method | ซ่อน endpoint จาก Swagger UI |
| `@Schema` บน DTO field | อธิบาย field + ใส่ตัวอย่าง |

> เปิด `http://localhost:8080/swagger-ui.html` แล้วทดสอบ API ได้เลยโดยไม่ต้องใช้ curl หรือ Postman
