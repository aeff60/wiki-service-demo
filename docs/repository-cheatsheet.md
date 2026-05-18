# Spring Data JPA Repository — Cheat Sheet

---

## 1. โครงสร้างพื้นฐาน

```java
public interface UserRepository extends JpaRepository<User, Long> {
    // Spring สร้าง implementation ให้อัตโนมัติ ไม่ต้องเขียน class
}
//                                            ^     ^
//                                         Entity  ประเภทของ Primary Key
```

`JpaRepository` มี method ให้ใช้ทันที:

| Method | ทำอะไร |
|---|---|
| `save(entity)` | INSERT หรือ UPDATE |
| `findById(id)` | SELECT WHERE id = ? → `Optional<T>` |
| `findAll()` | SELECT * |
| `deleteById(id)` | DELETE WHERE id = ? |
| `existsById(id)` | SELECT EXISTS |
| `count()` | SELECT COUNT(*) |

---

## 2. Derived Query — ตั้งชื่อ Method = ได้ SQL ฟรี

Spring แปลงชื่อ method เป็น SQL ให้อัตโนมัติ

### คำนำหน้า

| คำนำหน้า | ผลลัพธ์ |
|---|---|
| `findBy...` | SELECT → `T` หรือ `Optional<T>` หรือ `List<T>` |
| `existsBy...` | SELECT EXISTS → `boolean` |
| `countBy...` | SELECT COUNT → `long` |
| `deleteBy...` | DELETE |

### ตัวอย่างจากโปรเจกต์

```java
// UserRepository
boolean existsByEmail(String email);
// → SELECT COUNT(*) > 0 FROM users WHERE email = ?

Optional<User> findByEmail(String email);
// → SELECT * FROM users WHERE email = ? LIMIT 1

List<User> findByActiveTrue();
// → SELECT * FROM users WHERE active = true
```

```java
// SpaceRepository
Optional<Space> findBySlug(String slug);
// → SELECT * FROM spaces WHERE slug = ?

List<Space> findByOwnerId(Long ownerId);
// → SELECT * FROM spaces WHERE owner_id = ?
```

```java
// WikiPageRepository
List<WikiPage> findBySpaceId(Long spaceId);
// → SELECT * FROM pages WHERE space_id = ?

List<WikiPage> findBySpaceIdAndParentIsNull(Long spaceId);
// → SELECT * FROM pages WHERE space_id = ? AND parent_id IS NULL

Optional<WikiPage> findByIdAndSpaceId(Long id, Long spaceId);
// → SELECT * FROM pages WHERE id = ? AND space_id = ?
```

### Keyword ที่ใช้บ่อย

| Keyword | SQL ที่ได้ | ตัวอย่าง |
|---|---|---|
| `And` | `AND` | `findBySpaceIdAndParentIsNull` |
| `Or` | `OR` | `findByEmailOrDisplayName` |
| `IsNull` | `IS NULL` | `findByParentIsNull` |
| `IsNotNull` | `IS NOT NULL` | `findByParentIsNotNull` |
| `True` / `False` | `= true` / `= false` | `findByActiveTrue` |
| `OrderBy...Asc` | `ORDER BY ... ASC` | `findByPageIdOrderByCreatedAtAsc` |
| `OrderBy...Desc` | `ORDER BY ... DESC` | `findByPageIdOrderBySavedAtDesc` |
| `First` | `LIMIT 1` | `findFirstByPageIdOrderByVersionDesc` |

---

## 3. Optional — ป้องกัน NullPointerException

```java
Optional<User> findByEmail(String email);
```

```java
// วิธีใช้ใน Service
User user = userRepository.findByEmail(email)
        .orElseThrow(InvalidCredentialsException::new);  // โยน exception ถ้าไม่เจอ

// หรือ
Optional<User> opt = userRepository.findByEmail(email);
if (opt.isPresent()) { ... }

// หรือ
User user = userRepository.findByEmail(email)
        .orElse(null);
```

---

## 4. Custom Query ด้วย @Query

เมื่อชื่อ method ยาวเกินไป หรือ query ซับซ้อน

```java
// JPQL (ใช้ชื่อ Entity/field ไม่ใช่ชื่อตาราง)
@Query("SELECT p FROM WikiPage p WHERE p.space.id = :spaceId AND p.title LIKE %:keyword%")
List<WikiPage> searchByTitle(@Param("spaceId") Long spaceId, @Param("keyword") String keyword);

// Native SQL (ใช้ชื่อตารางใน DB)
@Query(value = "SELECT * FROM pages WHERE space_id = :spaceId", nativeQuery = true)
List<WikiPage> findBySpaceNative(@Param("spaceId") Long spaceId);
```

---

## 5. EntityManager — Full Control

ใช้เมื่อ query ซับซ้อนมาก เช่น Full-Text Search ของ PostgreSQL

```java
// WikiPageSearchRepositoryImpl.java
@Repository
public class WikiPageSearchRepositoryImpl implements WikiPageSearchRepository {

    @PersistenceContext
    private EntityManager em;

    public List<WikiPage> searchPages(String keyword, Long spaceId) {
        String sql = """
                SELECT * FROM pages
                WHERE space_id = :spaceId
                  AND search_vector @@ plainto_tsquery('english', :keyword)
                ORDER BY ts_rank(search_vector, plainto_tsquery('english', :keyword)) DESC
                """;

        return em.createNativeQuery(sql, WikiPage.class)
                .setParameter("spaceId", spaceId)
                .setParameter("keyword", keyword)
                .getResultList();
    }
}
```

> ใช้ Named Parameters (`:spaceId`) ไม่ใช่ `?` เพื่อป้องกัน SQL Injection

---

## 6. Custom Repository Interface (Pattern ในโปรเจกต์นี้)

เมื่อต้องการผสม JpaRepository + method ที่เขียน query เอง

```
WikiPageSearchRepository        ← interface กำหนด contract
       ↑ implements
WikiPageSearchRepositoryImpl    ← class เขียน query จริง

WikiPageRepository extends JpaRepository, WikiPageSearchRepository
       ↑ ใช้ใน Service
```

```java
// 1. กำหนด interface
public interface WikiPageSearchRepository {
    List<WikiPage> searchPages(String keyword, Long spaceId);
}

// 2. implement
@Repository
public class WikiPageSearchRepositoryImpl implements WikiPageSearchRepository {
    // ... EntityManager query
}

// 3. รวมทั้งหมดในที่เดียว
public interface WikiPageRepository
        extends JpaRepository<WikiPage, Long>, WikiPageSearchRepository {
    // Spring สร้าง CRUD + ดึง impl มาให้อัตโนมัติ
}
```

---

## 7. ใช้ใน Service

```java
@Service
public class UserService {

    private final UserRepository userRepository;  // inject ผ่าน constructor

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthResponse register(RegisterRequest request) {
        // ตรวจสอบก่อน save
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail());
        // ...

        User saved = userRepository.save(user);  // INSERT → คืน entity พร้อม id
        return new AuthResponse(saved.getId(), ...);
    }
}
```

---

## 8. สรุป เลือกใช้แบบไหน?

| สถานการณ์ | วิธีที่ใช้ |
|---|---|
| CRUD ธรรมดา | `JpaRepository` method (`save`, `findById`, `deleteById`) |
| query ง่าย ๆ 1-2 เงื่อนไข | Derived Query (ตั้งชื่อ method) |
| query ซับซ้อน / JPQL | `@Query` |
| Native SQL / PostgreSQL-specific | `EntityManager` + Custom Interface |
