# 17 - แบบทดสอบก่อนเรียน 50 ข้อ (Wiki Service — Spring Boot)

> ครอบคลุมเนื้อหาทั้งโปรเจกต์: HTTP Methods, Controller/Service, ResponseEntity, DTO, Validation, Exception, Testing, JPA, OpenAPI, Auth

---

## ข้อที่ 1
**HTTP Method ใดใช้สำหรับ "สร้างข้อมูลใหม่" ตามมาตรฐาน REST?**

- A) GET  
- B) PUT  
- C) POST  
- D) DELETE  

> ✅ **เฉลย: C) POST**

---

## ข้อที่ 2
**HTTP Method ใดใช้สำหรับ "ดึงข้อมูล" โดยไม่แก้ไขข้อมูลบนเซิร์ฟเวอร์?**

- A) POST  
- B) GET  
- C) PATCH  
- D) PUT  

> ✅ **เฉลย: B) GET**

---

## ข้อที่ 3
**HTTP Status Code ใดแสดงว่า "สร้างข้อมูลสำเร็จ"?**

- A) 200  
- B) 204  
- C) 201  
- D) 400  

> ✅ **เฉลย: C) 201**

---

## ข้อที่ 4
**HTTP Status Code 204 หมายความว่าอะไร?**

- A) Not Found  
- B) Bad Request  
- C) OK with body  
- D) No Content (สำเร็จแต่ไม่มี response body)  

> ✅ **เฉลย: D) No Content**

---

## ข้อที่ 5
**Annotation ใดใช้ประกาศว่า Class เป็น REST Controller ใน Spring Boot?**

- A) `@Service`  
- B) `@Component`  
- C) `@RestController`  
- D) `@Controller`  

> ✅ **เฉลย: C) @RestController**

---

## ข้อที่ 6
**`@RequestMapping("/api")` ที่ระดับ Class ทำหน้าที่อะไร?**

- A) กำหนด port ของแอป  
- B) กำหนด base path ของทุก endpoint ใน controller นั้น  
- C) ระบุว่า controller นี้รับเฉพาะ POST request  
- D) ผูก controller กับ database  

> ✅ **เฉลย: B) กำหนด base path ของทุก endpoint ใน controller นั้น**

---

## ข้อที่ 7
**`@PathVariable` ใช้รับค่าจากที่ใด?**

- A) Request body  
- B) Request header  
- C) URL path เช่น `/articles/{id}`  
- D) Query string เช่น `?id=1`  

> ✅ **เฉลย: C) URL path เช่น `/articles/{id}`**

---

## ข้อที่ 8
**`@RequestParam` ใช้รับค่าจากที่ใด?**

- A) URL path เช่น `/articles/1`  
- B) Request body JSON  
- C) Cookie  
- D) Query string เช่น `?title=java`  

> ✅ **เฉลย: D) Query string เช่น `?title=java`**

---

## ข้อที่ 9
**`@RequestBody` ใช้รับค่าจากที่ใด?**

- A) URL path  
- B) Query string  
- C) HTTP request body (มักเป็น JSON)  
- D) Request header  

> ✅ **เฉลย: C) HTTP request body**

---

## ข้อที่ 10
**`@Service` annotation ทำหน้าที่อะไร?**

- A) ประกาศว่า class เป็น REST endpoint  
- B) ทำให้ Spring จัดการ bean lifecycle ของ class นั้น และบ่งบอก layer ที่เป็น business logic  
- C) ผูก class กับ database table  
- D) สร้าง HTTP client อัตโนมัติ  

> ✅ **เฉลย: B)**

---

## ข้อที่ 11
**`ResponseEntity<T>` มีข้อดีอะไรเหนือกว่าการ return `T` ตรง ๆ?**

- A) ทำให้โค้ดสั้นลง  
- B) สามารถกำหนด HTTP status code และ header ได้  
- C) ทำให้ query ฐานข้อมูลเร็วขึ้น  
- D) ไม่มีข้อแตกต่าง  

> ✅ **เฉลย: B) สามารถกำหนด HTTP status code และ header ได้**

---

## ข้อที่ 12
**วิธีใดสร้าง `ResponseEntity` ที่มี status 201 Created?**

- A) `ResponseEntity.ok(body)`  
- B) `ResponseEntity.noContent().build()`  
- C) `ResponseEntity.status(HttpStatus.CREATED).body(body)`  
- D) `ResponseEntity.notFound().build()`  

> ✅ **เฉลย: C) `ResponseEntity.status(HttpStatus.CREATED).body(body)`**

---

## ข้อที่ 13
**DTO (Data Transfer Object) คืออะไร?**

- A) Entity class ที่ผูกกับ database table โดยตรง  
- B) Class ที่ใช้รับ/ส่งข้อมูลระหว่าง layer โดยไม่เปิดเผย entity ทั้งหมด  
- C) Interface ของ Spring Data JPA  
- D) Annotation สำหรับ validation  

> ✅ **เฉลย: B)**

---

## ข้อที่ 14
**Annotation ใดใช้ตรวจสอบว่า String field ต้องไม่ว่าง (ไม่ใช่ null และไม่ใช่ blank)?**

- A) `@NotNull`  
- B) `@NotEmpty`  
- C) `@NotBlank`  
- D) `@Size`  

> ✅ **เฉลย: C) @NotBlank**

---

## ข้อที่ 15
**`@NotNull` ต่างจาก `@NotBlank` อย่างไร?**

- A) `@NotNull` ใช้กับตัวเลขเท่านั้น  
- B) `@NotNull` ตรวจแค่ว่าไม่ใช่ null แต่ยอมรับ string ว่าง `""` ได้  
- C) `@NotNull` และ `@NotBlank` เหมือนกันทุกประการ  
- D) `@NotBlank` ใช้กับ Integer เท่านั้น  

> ✅ **เฉลย: B)**

---

## ข้อที่ 16
**Annotation ใดต้องใส่ที่ parameter ของ Controller method เพื่อให้ validation ทำงาน?**

- A) `@Validated`  
- B) `@Valid`  
- C) `@Checked`  
- D) `@Assert`  

> ✅ **เฉลย: B) @Valid**

---

## ข้อที่ 17
**`@ControllerAdvice` ใช้ทำอะไร?**

- A) เพิ่ม security layer  
- B) กำหนด global exception handler สำหรับทุก controller  
- C) สร้าง database migration  
- D) ประกาศ bean ใหม่  

> ✅ **เฉลย: B) กำหนด global exception handler สำหรับทุก controller**

---

## ข้อที่ 18
**`@ExceptionHandler(ArticleNotFoundException.class)` ที่อยู่ใน `@ControllerAdvice` จะทำงานเมื่อใด?**

- A) ทุกครั้งที่มี request เข้ามา  
- B) เมื่อมีการ throw `ArticleNotFoundException` จาก controller หรือ service  
- C) เมื่อ application start  
- D) เมื่อ database connection หลุด  

> ✅ **เฉลย: B)**

---

## ข้อที่ 19
**`MethodArgumentNotValidException` เกิดขึ้นเมื่อใด?**

- A) เมื่อ path variable ผิดประเภท  
- B) เมื่อ `@Valid` ตรวจสอบ request body แล้วพบว่าข้อมูลไม่ผ่าน validation  
- C) เมื่อ database ส่ง error  
- D) เมื่อ HTTP method ไม่ตรง  

> ✅ **เฉลย: B)**

---

## ข้อที่ 20
**JpaRepository มาจาก dependency ใด?**

- A) `spring-boot-starter-web`  
- B) `spring-boot-starter-test`  
- C) `spring-boot-starter-data-jpa`  
- D) `spring-boot-starter-security`  

> ✅ **เฉลย: C) spring-boot-starter-data-jpa**

---

## ข้อที่ 21
**`@Entity` annotation บอก Spring ว่าอะไร?**

- A) Class นี้เป็น REST Controller  
- B) Class นี้ map กับ database table  
- C) Class นี้เป็น Spring Bean  
- D) Class นี้ใช้ inject dependency  

> ✅ **เฉลย: B) Class นี้ map กับ database table**

---

## ข้อที่ 22
**`@Id` และ `@GeneratedValue(strategy = GenerationType.IDENTITY)` ใช้สำหรับอะไร?**

- A) กำหนดชื่อตารางใน database  
- B) ประกาศ primary key ที่ให้ database auto-increment  
- C) สร้าง foreign key  
- D) กำหนด index  

> ✅ **เฉลย: B) ประกาศ primary key ที่ให้ database auto-increment**

---

## ข้อที่ 23
**`@ManyToOne` ใน WikiPage entity หมายความว่าอะไร?**

- A) WikiPage หนึ่งชิ้นมีได้หลาย Space  
- B) WikiPage หลายชิ้นเป็นของ Space หนึ่งชิ้น  
- C) WikiPage หนึ่งชิ้นมีผู้เขียนได้หลายคน  
- D) ไม่มีความสัมพันธ์กับตารางอื่น  

> ✅ **เฉลย: B)**

---

## ข้อที่ 24
**Derived Query Method `findByTitleContainingIgnoreCase(String title)` ใน Spring Data JPA จะสร้าง SQL แบบใด?**

- A) `WHERE title = ?`  
- B) `WHERE title LIKE '%?%'`  
- C) `WHERE LOWER(title) LIKE LOWER('%?%')`  
- D) `WHERE title IS NOT NULL`  

> ✅ **เฉลย: C)**

---

## ข้อที่ 25
**`JpaRepository<WikiPage, Long>` หมายความว่าอะไร?**

- A) Repository จัดการ entity ชื่อ `Long` และใช้ `WikiPage` เป็น primary key  
- B) Repository จัดการ entity `WikiPage` โดยมี primary key ประเภท `Long`  
- C) Repository รับ list ของ `WikiPage` และคืนค่า `Long`  
- D) Repository เชื่อมต่อกับ 2 ตาราง  

> ✅ **เฉลย: B)**

---

## ข้อที่ 26
**เมธอด `findAll()` ของ JpaRepository คืนค่าประเภทอะไร?**

- A) `Optional<T>`  
- B) `T`  
- C) `List<T>`  
- D) `Page<T>`  

> ✅ **เฉลย: C) List<T>**

---

## ข้อที่ 27
**เหตุใด `findById()` จึงคืนค่าเป็น `Optional<T>` แทน `T`?**

- A) เพราะ JPA บังคับให้ใช้ Optional  
- B) เพื่อบ่งบอกว่าอาจไม่พบข้อมูล ป้องกัน NullPointerException  
- C) เพื่อให้ query เร็วขึ้น  
- D) เพราะ Long ไม่รองรับ direct return  

> ✅ **เฉลย: B)**

---

## ข้อที่ 28
**`Optional.orElseThrow()` ทำอะไร?**

- A) คืนค่า null ถ้าไม่มีข้อมูล  
- B) คืนค่าที่อยู่ใน Optional ถ้ามี ถ้าไม่มีจะ throw exception  
- C) แปลง Optional เป็น List  
- D) บันทึกค่าลง database  

> ✅ **เฉลย: B)**

---

## ข้อที่ 29
**ในโปรเจกต์นี้ `ArticleNotFoundException` extends class ใด?**

- A) `Exception`  
- B) `Error`  
- C) `RuntimeException`  
- D) `IllegalArgumentException`  

> ✅ **เฉลย: C) RuntimeException**

---

## ข้อที่ 30
**ใน `ArticleService.createArticle()` ทำไมต้อง query `SpaceRepository` ก่อน save `WikiPage`?**

- A) เพื่อ validate รูปแบบ spaceId  
- B) เพราะ `WikiPage` มี Foreign Key `space_id` ที่ต้อง reference `Space` จริงใน database  
- C) เพื่อสร้าง slug  
- D) เพราะ JPA บังคับให้ทำ  

> ✅ **เฉลย: B)**

---

## ข้อที่ 31
**`generateSlug(title)` ใน `ArticleService` ต่อ `System.currentTimeMillis()` ท้าย slug เพื่ออะไร?**

- A) เพื่อให้ slug สั้นลง  
- B) เพื่อป้องกัน slug ซ้ำกันเมื่อมี title เหมือนกัน  
- C) เพื่อให้ URL อ่านง่ายขึ้น  
- D) เพราะ database กำหนด constraint นี้  

> ✅ **เฉลย: B)**

---

## ข้อที่ 32
**`@ExtendWith(MockitoExtension.class)` ใช้ทำอะไรในการเขียน unit test?**

- A) เปิดใช้งาน Spring Application Context เต็มรูปแบบ  
- B) เปิดใช้งาน Mockito สำหรับสร้าง mock object อัตโนมัติ  
- C) โหลด application.properties สำหรับ test  
- D) เปิด H2 in-memory database  

> ✅ **เฉลย: B)**

---

## ข้อที่ 33
**`@Mock` annotation ใน Mockito ทำอะไร?**

- A) Inject bean จาก Spring Context  
- B) สร้าง mock object ที่จำลองพฤติกรรมของ real object  
- C) สร้าง test database  
- D) ประกาศ test method  

> ✅ **เฉลย: B)**

---

## ข้อที่ 34
**`when(repo.findById(1L)).thenReturn(Optional.of(page))` หมายความว่าอะไร?**

- A) เรียก `findById(1L)` จริงบน database  
- B) บอก mock ว่า เมื่อถูกเรียก `findById(1L)` ให้คืน `Optional.of(page)`  
- C) ลบ record id=1 ออกจาก database  
- D) สร้าง page ใหม่ใน database  

> ✅ **เฉลย: B)**

---

## ข้อที่ 35
**`verify(repository).deleteById(1L)` ทำอะไร?**

- A) คืนค่า true ถ้าลบสำเร็จ  
- B) ตรวจสอบว่า `deleteById(1L)` ถูกเรียกจริงในระหว่าง test  
- C) เรียก `deleteById(1L)` จริงบน database  
- D) Reset mock ให้กลับมาเป็น default  

> ✅ **เฉลย: B)**

---

## ข้อที่ 36
**`MockMvc` ใช้ทำอะไรใน Controller Test?**

- A) สร้าง database connection จำลอง  
- B) จำลอง HTTP request/response สำหรับ test controller โดยไม่ต้อง start server จริง  
- C) Mock service layer อัตโนมัติ  
- D) เปิดใช้งาน JPA  

> ✅ **เฉลย: B)**

---

## ข้อที่ 37
**`jsonPath("$.title").value("Spring Guide")` ใน MockMvc test ตรวจสอบอะไร?**

- A) ตรวจว่า URL path มีคำว่า title  
- B) ตรวจว่า response JSON มี field `title` และมีค่าเป็น `"Spring Guide"`  
- C) ตรวจ HTTP status code  
- D) ตรวจ request header  

> ✅ **เฉลย: B)**

---

## ข้อที่ 38
**`MockMvcBuilders.standaloneSetup(controller).build()` ต่างจาก `@WebMvcTest` อย่างไร?**

- A) `standaloneSetup` โหลด Spring Context ทั้งหมด  
- B) `standaloneSetup` สร้าง MockMvc ที่ test เฉพาะ controller ที่ระบุ ไม่โหลด Spring Context  
- C) ทั้งสองเหมือนกัน  
- D) `standaloneSetup` ต้องการ database จริง  

> ✅ **เฉลย: B)**

---

## ข้อที่ 39
**SpringDoc OpenAPI (`springdoc-openapi-starter-webmvc-ui`) ให้อะไรกับ project?**

- A) เพิ่ม security layer อัตโนมัติ  
- B) สร้าง API documentation และ Swagger UI ที่ `/swagger-ui.html` อัตโนมัติ  
- C) จัดการ database migration  
- D) เพิ่ม caching layer  

> ✅ **เฉลย: B)**

---

## ข้อที่ 40
**`@Operation(summary = "ดึงบทความทั้งหมด")` ทำอะไร?**

- A) กำหนด SQL query  
- B) เพิ่ม description ให้ endpoint นั้นใน Swagger UI  
- C) ซ่อน endpoint จาก Swagger  
- D) กำหนด rate limit  

> ✅ **เฉลย: B)**

---

## ข้อที่ 41
**`@Hidden` annotation ใน SpringDoc ทำอะไร?**

- A) เข้ารหัส response  
- B) ซ่อน endpoint นั้นไม่ให้แสดงใน Swagger UI  
- C) ปิด endpoint ไม่ให้รับ request  
- D) Log request โดยอัตโนมัติ  

> ✅ **เฉลย: B)**

---

## ข้อที่ 42
**ใน `application.properties` ค่าใดใช้ตั้งชื่อฐานข้อมูล PostgreSQL?**

- A) `spring.datasource.username`  
- B) `spring.datasource.url` (ระบุชื่อ database ใน JDBC URL)  
- C) `spring.jpa.database`  
- D) `server.port`  

> ✅ **เฉลย: B)**

---

## ข้อที่ 43
**`spring.jpa.hibernate.ddl-auto=update` หมายความว่าอะไร?**

- A) ลบและสร้าง schema ใหม่ทุกครั้งที่ start  
- B) Hibernate จะ update schema ให้ตรงกับ entity โดยไม่ลบข้อมูลเดิม  
- C) ไม่ทำอะไรกับ schema  
- D) Validate ว่า schema ตรงกับ entity ถ้าไม่ตรงให้ error  

> ✅ **เฉลย: B)**

---

## ข้อที่ 44
**ใน `WikiPage` entity `@CreationTimestamp` ทำอะไร?**

- A) กำหนดวันที่ manually  
- B) Hibernate set ค่า timestamp อัตโนมัติเมื่อสร้าง record ใหม่  
- C) Validate ว่า field ไม่ว่าง  
- D) สร้าง index บน timestamp column  

> ✅ **เฉลย: B)**

---

## ข้อที่ 45
**`@Column(nullable = false)` ใน entity หมายความว่าอะไร?**

- A) ห้ามใส่ค่า  
- B) Column นั้นต้องมีค่า ไม่อนุญาตให้เป็น NULL ในฐานข้อมูล  
- C) Column นี้เป็น primary key  
- D) Column นี้ unique  

> ✅ **เฉลย: B)**

---

## ข้อที่ 46
**Spring Security ใช้ `UserDetailsService` เพื่ออะไร?**

- A) จัดการ database connection  
- B) โหลดข้อมูลผู้ใช้จาก data source เพื่อใช้ใน authentication  
- C) Hash password  
- D) สร้าง JWT token  

> ✅ **เฉลย: B)**

---

## ข้อที่ 47
**`BCryptPasswordEncoder` ใช้ทำอะไร?**

- A) เข้ารหัส JWT token  
- B) Hash password ก่อนบันทึกลง database ด้วย BCrypt algorithm  
- C) ตรวจสอบ email format  
- D) สร้าง session token  

> ✅ **เฉลย: B)**

---

## ข้อที่ 48
**ใน REST API ควรใช้ `@PutMapping` หรือ `@PatchMapping` เมื่อใด?**

- A) `PUT` แก้ไขบาง field, `PATCH` แทนที่ทั้ง resource  
- B) `PUT` แทนที่ทั้ง resource, `PATCH` แก้ไขบาง field  
- C) ทั้งสองใช้แทนกันได้ทุกกรณี  
- D) `PUT` ใช้สร้างข้อมูล, `PATCH` ใช้ลบข้อมูล  

> ✅ **เฉลย: B)**

---

## ข้อที่ 49
**`ArticleResponse` ใน project นี้รับ `WikiPage` เป็น constructor parameter เพื่ออะไร?**

- A) เพื่อบันทึก WikiPage ลง database  
- B) เพื่อ map ข้อมูลจาก entity ไปยัง DTO ที่ส่งให้ client โดยไม่ expose entity โดยตรง  
- C) เพื่อ validate ข้อมูล  
- D) เพื่อสร้าง slug  

> ✅ **เฉลย: B)**

---

## ข้อที่ 50
**ข้อใดคือลำดับ layer ที่ถูกต้องของ request ใน Spring Boot REST API นี้?**

- A) Database → Service → Controller → Client  
- B) Client → Service → Controller → Database  
- C) Client → Controller → Service → Repository → Database  
- D) Client → Repository → Service → Controller → Database  

> ✅ **เฉลย: C) Client → Controller → Service → Repository → Database**

---

## สรุปหัวข้อที่ครอบคลุม (ข้อ 1–50)

| หัวข้อ | ข้อที่ |
|---|---|
| HTTP Methods & Status Codes | 1–4 |
| Controller Annotations | 5–10 |
| ResponseEntity | 11–12 |
| DTO & Validation | 13–19 |
| Spring Data JPA | 20–28 |
| Exception Handling | 29–30 |
| ArticleService Logic | 31 |
| Unit Testing (Mockito) | 32–35 |
| Controller Testing (MockMvc) | 36–38 |
| SpringDoc OpenAPI | 39–41 |
| Application Properties & JPA Config | 42–45 |
| Spring Security | 46–47 |
| REST Best Practices | 48 |
| DTO Pattern | 49 |
| Architecture & Layer | 50 |

---

# ส่วนที่ 2 — GitLab (ข้อ 51–60)

---

## ข้อที่ 51
**GitLab CI/CD ใช้ไฟล์ชื่ออะไรในการกำหนด pipeline?**

- A) `Jenkinsfile`  
- B) `.github/workflows/*.yml`  
- C) `.gitlab-ci.yml`  
- D) `ci-config.yaml`  

> ✅ **เฉลย: C) `.gitlab-ci.yml`**

---

## ข้อที่ 52
**ใน `.gitlab-ci.yml` คำว่า `stages` ใช้กำหนดอะไร?**

- A) ชื่อ branch ที่อนุญาต  
- B) ลำดับขั้นตอนของ pipeline เช่น build → test → deploy  
- C) Environment variable  
- D) Docker image ที่ใช้  

> ✅ **เฉลย: B) ลำดับขั้นตอนของ pipeline**

---

## ข้อที่ 53
**`GitLab Runner` คืออะไร?**

- A) Bot สำหรับ review code อัตโนมัติ  
- B) Agent ที่รัน CI/CD job ตามที่ `.gitlab-ci.yml` กำหนด  
- C) Plugin สำหรับ merge request  
- D) Dashboard สำหรับดู pipeline  

> ✅ **เฉลย: B) Agent ที่รัน CI/CD job**

---

## ข้อที่ 54
**`only: - main` ใน job ของ `.gitlab-ci.yml` หมายความว่าอะไร?**

- A) Job นี้รันเฉพาะบน GitLab Runner ชื่อ main  
- B) Job นี้รันเฉพาะเมื่อมี push หรือ trigger บน branch `main`  
- C) Job นี้รันทุก branch ยกเว้น main  
- D) Job นี้เป็น main job ของ pipeline  

> ✅ **เฉลย: B)**

---

## ข้อที่ 55
**Merge Request (MR) ใน GitLab ใช้ทำอะไร?**

- A) Merge database schema อัตโนมัติ  
- B) ยื่นขอรวม code จาก branch หนึ่งไปยังอีก branch พร้อม review  
- C) สร้าง branch ใหม่อัตโนมัติ  
- D) Deploy code ไปยัง production  

> ✅ **เฉลย: B)**

---

## ข้อที่ 56
**`Protected Branch` ใน GitLab คืออะไร?**

- A) Branch ที่ encrypt ด้วย password  
- B) Branch ที่จำกัดสิทธิ์การ push/merge เฉพาะบางบทบาท เช่น ห้าม force push หรือ push ตรง  
- C) Branch ที่ backup อัตโนมัติทุกชั่วโมง  
- D) Branch สำหรับ hotfix เท่านั้น  

> ✅ **เฉลย: B)**

---

## ข้อที่ 57
**GitLab Container Registry ใช้เก็บอะไร?**

- A) Source code backup  
- B) Docker image ที่ build จาก pipeline  
- C) Database dump  
- D) SSL certificate  

> ✅ **เฉลย: B) Docker image**

---

## ข้อที่ 58
**ใน `.gitlab-ci.yml` keyword `artifacts` ใช้ทำอะไร?**

- A) กำหนด Docker image  
- B) เก็บไฟล์ผลลัพธ์จาก job (เช่น test report, jar file) ให้ job ถัดไปหรือ user ดาวน์โหลดได้  
- C) กำหนด environment variable  
- D) ระบุ branch ที่อนุญาต  

> ✅ **เฉลย: B)**

---

## ข้อที่ 59
**`CI/CD Variable` ใน GitLab Settings ใช้ทำอะไร?**

- A) กำหนดธีมของ GitLab UI  
- B) เก็บ secret เช่น password, API key ให้ pipeline ใช้ได้โดยไม่ต้อง hardcode ใน `.gitlab-ci.yml`  
- C) กำหนด runner tag  
- D) ตั้งค่า merge strategy  

> ✅ **เฉลย: B)**

---

## ข้อที่ 60
**`git clone` กับ `git pull` ต่างกันอย่างไร?**

- A) `git clone` ดาวน์โหลดเฉพาะ branch ล่าสุด, `git pull` ดาวน์โหลดทั้งหมด  
- B) `git clone` คัดลอก repository ใหม่ทั้งหมดครั้งแรก, `git pull` ดึงการเปลี่ยนแปลงล่าสุดมา merge กับ local  
- C) ทั้งสองเหมือนกัน  
- D) `git pull` ใช้เฉพาะ GitLab, `git clone` ใช้ได้ทุก platform  

> ✅ **เฉลย: B)**

---

# ส่วนที่ 3 — AWS EC2 (ข้อ 61–70)

---

## ข้อที่ 61
**AWS EC2 ย่อมาจากอะไร?**

- A) Elastic Container Cloud  
- B) Elastic Compute Cloud  
- C) Extended Cloud Computing  
- D) Enterprise Cloud Controller  

> ✅ **เฉลย: B) Elastic Compute Cloud**

---

## ข้อที่ 62
**`Instance Type` ของ EC2 เช่น `t3.micro` หมายถึงอะไร?**

- A) ชื่อ datacenter ที่ติดตั้ง  
- B) ขนาด CPU, RAM, และ network performance ของ virtual machine  
- C) ชื่อ AMI ที่ใช้  
- D) Region ที่ deploy  

> ✅ **เฉลย: B)**

---

## ข้อที่ 63
**AMI (Amazon Machine Image) คืออะไร?**

- A) Network configuration template  
- B) Template ที่ประกอบด้วย OS, software, และ configuration สำหรับสร้าง EC2 instance  
- C) Load balancer configuration  
- D) IAM policy template  

> ✅ **เฉลย: B) Template สำหรับสร้าง EC2 instance**

---

## ข้อที่ 64
**`Security Group` ใน EC2 ทำหน้าที่อะไร?**

- A) จัดการสิทธิ์ผู้ใช้ภายใน OS  
- B) กำหนด inbound/outbound traffic rules ให้ instance (firewall ระดับ virtual)  
- C) เข้ารหัส EBS volume  
- D) Backup instance อัตโนมัติ  

> ✅ **เฉลย: B)**

---

## ข้อที่ 65
**ถ้าต้องการให้ Spring Boot app บน EC2 รับ traffic ผ่าน port 8080 ต้องทำอะไร?**

- A) เปิด port 8080 ใน OS firewall เท่านั้น  
- B) เพิ่ม Inbound Rule ใน Security Group อนุญาต port 8080  
- C) ขอ Elastic IP  
- D) Attach IAM Role  

> ✅ **เฉลย: B)**

---

## ข้อที่ 66
**`Key Pair` ใน EC2 ใช้ทำอะไร?**

- A) Encrypt EBS storage  
- B) ใช้ authenticate การ SSH เข้าสู่ instance (private key อยู่กับ user, public key อยู่ใน instance)  
- C) ตั้งค่า VPC  
- D) สร้าง IAM user  

> ✅ **เฉลย: B)**

---

## ข้อที่ 67
**`Elastic IP` คืออะไร?**

- A) IP แบบ dynamic ที่เปลี่ยนทุกครั้งที่ start instance  
- B) Static public IP ที่จอง (allocate) ไว้กับ account สามารถผูกกับ instance ได้  
- C) Private IP ภายใน VPC  
- D) IP ที่ใช้สำหรับ load balancer เท่านั้น  

> ✅ **เฉลย: B)**

---

## ข้อที่ 68
**`EBS (Elastic Block Store)` ทำหน้าที่อะไรใน EC2?**

- A) Object storage เหมือน Google Drive  
- B) Virtual hard disk ที่ attach กับ instance ใช้เก็บข้อมูลและ OS  
- C) CDN สำหรับ static files  
- D) Database service  

> ✅ **เฉลย: B)**

---

## ข้อที่ 69
**เมื่อ Stop EC2 instance แล้ว Start ใหม่ สิ่งใดที่อาจเปลี่ยนแปลง?**

- A) EBS data  
- B) Key Pair  
- C) Public IP (ถ้าไม่ได้ใช้ Elastic IP)  
- D) Security Group  

> ✅ **เฉลย: C) Public IP**

---

## ข้อที่ 70
**คำสั่งใดใช้ SSH เข้า EC2 instance ที่ใช้ key file `mykey.pem` และ IP `54.1.2.3`?**

- A) `ssh ubuntu@54.1.2.3`  
- B) `ssh -i mykey.pem ec2-user@54.1.2.3`  
- C) `scp mykey.pem ec2-user@54.1.2.3`  
- D) `ssh --key mykey.pem 54.1.2.3`  

> ✅ **เฉลย: B) `ssh -i mykey.pem ec2-user@54.1.2.3`**

---

## สรุปหัวข้อที่ครอบคลุม (ข้อ 51–70)

| หัวข้อ | ข้อที่ |
|---|---|
| GitLab CI/CD Pipeline | 51–53 |
| GitLab Branch & MR | 54–56 |
| GitLab Registry & Artifacts | 57–58 |
| GitLab Variables & Git Commands | 59–60 |
| AWS EC2 Basics | 61–63 |
| EC2 Security Group & Key Pair | 64–66 |
| EC2 Elastic IP & EBS | 67–68 |
| EC2 Lifecycle & SSH | 69–70 |
