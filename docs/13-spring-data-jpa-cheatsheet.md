# Spring Data JPA — Cheat Sheet (PostgreSQL)

ใช้กับ: `spring-boot-starter-data-jpa` + Hibernate + PostgreSQL  
Pattern หลัก: `JpaRepository` → ได้ CRUD ฟรี + Spring Data method naming + native SQL สำหรับ full-text search

---

## 1. Dependency

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## 2. application.properties

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/wiki_db
spring.datasource.username=postgres
spring.datasource.password=supersecret

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

| `ddl-auto` | ความหมาย |
|------------|----------|
| `create` | ลบแล้วสร้าง table ใหม่ทุกครั้ง (ระวัง — ข้อมูลหาย) |
| `update` | อัปเดต schema ให้ตรงกับ Entity (ใช้สำหรับ dev) |
| `validate` | เช็คว่า schema ตรงไหม ไม่แก้ไข (ใช้สำหรับ production) |
| `none` | ปล่อยตามเดิม ไม่ทำอะไร |

---

## 3. Entity — Annotation ที่ใช้บ่อย

| Annotation | ใช้ทำอะไร |
|------------|----------|
| `@Entity` | บอกว่า class นี้ map กับ table |
| `@Table(name = "...")` | ตั้งชื่อ table (ถ้าไม่ใส่ใช้ชื่อ class) |
| `@Id` | กำหนด primary key |
| `@GeneratedValue(strategy = IDENTITY)` | auto-increment ตาม database |
| `@Column(nullable, length, unique, name)` | ตั้งค่า column |
| `@Column(columnDefinition = "TEXT")` | กำหนด column type เองตรงๆ |
| `@CreationTimestamp` | Hibernate ใส่ค่าอัตโนมัติตอน insert |
| `@UpdateTimestamp` | Hibernate ใส่ค่าอัตโนมัติตอน update |
| `@Transient` | field นี้ไม่ map กับ column ใดๆ |
| `@Enumerated(EnumType.STRING)` | เก็บ enum เป็น string ใน database |
| `@ManyToOne` + `@JoinColumn` | FK ไปยัง entity อื่น |
| `@OneToMany(mappedBy = "...")` | อีกฝั่งของ @ManyToOne |

---

## 4. Entity ทุกตัวในโปรเจกต์นี้

### User

```java
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 60)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;          // ADMIN, EDITOR, VIEWER

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
```

### Space

```java
@Entity
@Table(name = "spaces")
public class Space {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String slug;        // ใช้ใน URL เช่น /spaces/engineering

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
```

### Page

```java
@Entity
@Table(name = "pages")
public class Page {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "space_id", nullable = false)
    private Space space;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Page parent;        // null = root page

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, unique = true, length = 200)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
```

### PageRevision

```java
@Entity
@Table(name = "page_revisions")
public class PageRevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id", nullable = false)
    private Page page;

    @Column(columnDefinition = "TEXT")
    private String contentSnapshot;     // สำเนา content ณ เวลานั้น

    @Column(nullable = false)
    private int version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "editor_id")
    private User editor;

    @CreationTimestamp
    private LocalDateTime savedAt;
}
```

### Comment

```java
@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id", nullable = false)
    private Page page;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String body;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
```

### Tag + PageTag

```java
@Entity
@Table(name = "tags")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;
}
```

```java
// junction table ระหว่าง Page กับ Tag
@Entity
@Table(name = "page_tags")
public class PageTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "page_id")
    private Page page;

    @ManyToOne @JoinColumn(name = "tag_id")
    private Tag tag;
}
```

### Upload

```java
@Entity
@Table(name = "uploads")
public class Upload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String originalFilename;

    @Column(nullable = false)
    private String storedPath;      // path จริงในระบบ / object storage key

    @Column(nullable = false)
    private String contentType;

    private long sizeBytes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    @CreationTimestamp
    private LocalDateTime uploadedAt;
}
```

---

## 5. Repository ทุกตัว

แต่ละ Repository `extends JpaRepository<Entity, Long>` → ได้ CRUD มาฟรี

### UserRepository

```java
public interface UserRepository extends JpaRepository<User, Long> {

    // register — ตรวจ email ซ้ำก่อน save
    boolean existsByEmail(String email);

    // login — ดึง user จาก email
    Optional<User> findByEmail(String email);

    // listUsers — ดึงเฉพาะที่ active อยู่
    List<User> findByActiveTrue();
}
```

### SpaceRepository

```java
public interface SpaceRepository extends JpaRepository<Space, Long> {

    // getSpace by slug (ใช้ใน URL)
    Optional<Space> findBySlug(String slug);

    // listSpaces ของ owner คนนี้
    List<Space> findByOwnerId(Long ownerId);

    // เช็คว่า slug ซ้ำไหม
    boolean existsBySlug(String slug);
}
```

### PageRepository

```java
public interface PageRepository extends JpaRepository<Page, Long> {

    // listPages ทั้งหมดใน Space
    List<Page> findBySpaceId(Long spaceId);

    // listPages ที่เป็น root (parent = null) → tree level 1
    List<Page> findBySpaceIdAndParentIsNull(Long spaceId);

    // listPages ลูกของ parent
    List<Page> findByParentId(Long parentId);

    // getPage by slug
    Optional<Page> findBySlug(String slug);

    // getPage ตาม id และต้องอยู่ใน space นี้ (ป้องกัน cross-space access)
    Optional<Page> findByIdAndSpaceId(Long id, Long spaceId);
}
```

### PageRevisionRepository

```java
public interface PageRevisionRepository extends JpaRepository<PageRevision, Long> {

    // listRevisions เรียงจากใหม่ไปเก่า
    List<PageRevision> findByPageIdOrderBySavedAtDesc(Long pageId);

    // revision ล่าสุดของ page (ใช้หา version ถัดไป)
    Optional<PageRevision> findFirstByPageIdOrderByVersionDesc(Long pageId);

    // getRevision ตาม id และต้องเป็น page นี้
    Optional<PageRevision> findByIdAndPageId(Long id, Long pageId);
}
```

### CommentRepository

```java
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // listComments เรียงจากเก่าไปใหม่
    List<Comment> findByPageIdOrderByCreatedAtAsc(Long pageId);

    // deleteComment — ตรวจว่า comment นั้นเป็นของ page นี้
    Optional<Comment> findByIdAndPageId(Long id, Long pageId);
}
```

### TagRepository

```java
public interface TagRepository extends JpaRepository<Tag, Long> {

    // หา tag จากชื่อ — ใช้คู่กับ findOrCreate pattern
    Optional<Tag> findByName(String name);

    // listTags — ใช้ findAll() มาฟรีจาก JpaRepository
}
```

### UploadRepository

```java
public interface UploadRepository extends JpaRepository<Upload, Long> {

    // ดึง upload ที่ user คนนี้อัปโหลด
    List<Upload> findByUploadedById(Long userId);
}
```

---

## 6. Pattern ที่ใช้บ่อย

### findOrCreate — สร้าง Tag ถ้ายังไม่มี

```java
// TagService
public Tag findOrCreate(String name) {
    return tagRepository.findByName(name)
            .orElseGet(() -> tagRepository.save(new Tag(name)));
}
```

### Soft Delete — deactivateUser (ไม่ลบข้อมูลออกจาก DB จริง)

```java
// UserService
public void deactivateUser(Long id) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
    user.setActive(false);
    userRepository.save(user);
}
```

### Auto-save Revision — บันทึกทุกครั้งที่ updatePage

```java
// PageService
public Page updatePage(Long id, PageUpdateRequest request) {
    Page page = pageRepository.findById(id)
            .orElseThrow(() -> new PageNotFoundException(id));

    // บันทึก snapshot ก่อนแก้ไข
    int nextVersion = pageRevisionRepository
            .findFirstByPageIdOrderByVersionDesc(id)
            .map(r -> r.getVersion() + 1)
            .orElse(1);

    PageRevision revision = new PageRevision();
    revision.setPage(page);
    revision.setContentSnapshot(page.getContent());
    revision.setVersion(nextVersion);
    pageRevisionRepository.save(revision);

    // แก้ไข page
    page.setTitle(request.getTitle());
    page.setContent(request.getContent());
    return pageRepository.save(page);
}
```

### restoreRevision

```java
public Page restoreRevision(Long pageId, Long revisionId) {
    PageRevision revision = pageRevisionRepository
            .findByIdAndPageId(revisionId, pageId)
            .orElseThrow(() -> new RevisionNotFoundException(revisionId));

    Page page = revision.getPage();
    page.setContent(revision.getContentSnapshot());
    return pageRepository.save(page);
}
```

---

## 7. Full-Text Search — PostgreSQL tsvector

PostgreSQL มี full-text search ในตัว ใช้ `tsvector` และ `to_tsquery`

### Migration SQL — เพิ่ม column และ index

```sql
ALTER TABLE pages ADD COLUMN search_vector tsvector;

UPDATE pages
SET search_vector = to_tsvector('english', title || ' ' || coalesce(content, ''));

CREATE INDEX idx_pages_search ON pages USING GIN(search_vector);
```

### SearchRepository — interface แยก

```java
public interface SearchRepository {
    List<Page> searchPages(String keyword, Long spaceId);
}
```

### SearchRepositoryImpl — native SQL + EntityManager

```java
@Repository
public class SearchRepositoryImpl implements SearchRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Page> searchPages(String keyword, Long spaceId) {
        String sql = """
                SELECT * FROM pages
                WHERE space_id = :spaceId
                  AND search_vector @@ plainto_tsquery('english', :keyword)
                ORDER BY ts_rank(search_vector, plainto_tsquery('english', :keyword)) DESC
                """;

        return em.createNativeQuery(sql, Page.class)
                .setParameter("spaceId", spaceId)
                .setParameter("keyword", keyword)
                .getResultList();
    }
}
```

### รวม SearchRepository เข้ากับ PageRepository

```java
public interface PageRepository extends JpaRepository<Page, Long>, SearchRepository {
    // derived queries ...
}
```

> `@@` คือ operator "matches" ของ PostgreSQL  
> `plainto_tsquery` แปลง keyword ธรรมดาเป็น query อัตโนมัติ  
> `ts_rank` เรียงผลลัพธ์ตามความเกี่ยวข้อง

---

## 8. Derived Query — คำสำคัญที่ใช้ในโปรเจกต์นี้

```
findBy[Field][Condition]([params])
```

| Method | SQL ที่ได้ |
|--------|-----------|
| `findBySpaceId(Long id)` | `WHERE space_id = ?` |
| `findByIdAndSpaceId(Long id, Long sid)` | `WHERE id = ? AND space_id = ?` |
| `findBySlug(String slug)` | `WHERE slug = ?` |
| `findByActiveTrue()` | `WHERE active = true` |
| `findByParentIsNull()` | `WHERE parent_id IS NULL` |
| `findBySpaceIdAndParentIsNull(Long id)` | `WHERE space_id = ? AND parent_id IS NULL` |
| `findByPageIdOrderBySavedAtDesc(Long id)` | `WHERE page_id = ? ORDER BY saved_at DESC` |
| `findFirstByPageIdOrderByVersionDesc(Long id)` | `WHERE page_id = ? ORDER BY version DESC LIMIT 1` |
| `existsByEmail(String email)` | `SELECT COUNT(*) > 0 WHERE email = ?` |
| `existsBySlug(String slug)` | `SELECT COUNT(*) > 0 WHERE slug = ?` |

---

## 9. Method ที่ได้ฟรีจาก JpaRepository

```java
// CREATE / UPDATE
repository.save(entity);           // insert ถ้าใหม่, update ถ้ามี id แล้ว
repository.saveAll(list);

// READ
repository.findById(id);           // Optional<T>
repository.findAll();              // List<T>
repository.findAll(Sort.by("createdAt").descending());
repository.count();                // long
repository.existsById(id);         // boolean

// DELETE
repository.deleteById(id);
repository.delete(entity);
repository.deleteAll();
```

---

## 10. โครงสร้างไฟล์

```
entity/
  User.java
  Space.java
  Page.java
  PageRevision.java
  Comment.java
  Tag.java
  PageTag.java
  Upload.java
repository/
  UserRepository.java
  SpaceRepository.java
  PageRepository.java              ← extends JpaRepository + SearchRepository
  PageRevisionRepository.java
  CommentRepository.java
  TagRepository.java
  UploadRepository.java
  SearchRepository.java            ← interface สำหรับ full-text search
  SearchRepositoryImpl.java        ← native SQL + EntityManager
service/
  UserService.java
  SpaceService.java
  PageService.java                 ← auto-save revision ทุกครั้งที่ update
  ...
resources/
  application.properties
```

---

## 11. สรุป CRUD ของโปรเจกต์นี้

| Resource | Create | Read | Update | Delete |
|----------|--------|------|--------|--------|
| User | `save(user)` | `findById`, `findByEmail`, `findByActiveTrue` | `findById` → set → `save` | set `active=false` → `save` (soft) |
| Space | `save(space)` | `findBySlug`, `findByOwnerId` | `findById` → set → `save` | `deleteById` |
| Page | `save(page)` | `findBySpaceId`, `findBySlug`, `findByIdAndSpaceId` | save revision → set → `save` | `deleteById` |
| PageRevision | `save(revision)` (auto ทุก update) | `findByPageIdOrderBySavedAtDesc` | copy content → `save` page | — |
| Comment | `save(comment)` | `findByPageIdOrderByCreatedAtAsc` | — | `deleteById` |
| Tag | `findByName` → `save` ถ้าไม่มี | `findAll()` | — | — |
| Upload | `save(upload)` | `findByUploadedById` | — | — |
