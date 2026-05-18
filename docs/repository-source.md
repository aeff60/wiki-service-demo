# Repository — Source Code

`package com.example.wiki_service.repository`

---

## UserRepository.java

```java
package com.example.wiki_service.repository;

import com.example.wiki_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    List<User> findByActiveTrue();
}
```

---

## SpaceRepository.java

```java
package com.example.wiki_service.repository;

import com.example.wiki_service.entity.Space;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpaceRepository extends JpaRepository<Space, Long> {

    Optional<Space> findBySlug(String slug);

    List<Space> findByOwnerId(Long ownerId);

    boolean existsBySlug(String slug);
}
```

---

## WikiPageSearchRepository.java

> interface กำหนด contract สำหรับ full-text search  
> ถูก implement ใน `WikiPageSearchRepositoryImpl`

```java
package com.example.wiki_service.repository;

import com.example.wiki_service.entity.WikiPage;

import java.util.List;

public interface WikiPageSearchRepository {
    List<WikiPage> searchPages(String keyword, Long spaceId);
}
```

---

## WikiPageSearchRepositoryImpl.java

> ใช้ Native SQL + PostgreSQL full-text search (`@@` operator, `plainto_tsquery`)  
> `EntityManager` ให้ความยืดหยุ่นกว่า Spring Data method naming

```java
package com.example.wiki_service.repository;

import com.example.wiki_service.entity.WikiPage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class WikiPageSearchRepositoryImpl implements WikiPageSearchRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    @SuppressWarnings("unchecked")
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

---

## WikiPageRepository.java

> extends ทั้ง `JpaRepository` และ `WikiPageSearchRepository`  
> ได้ทั้ง CRUD อัตโนมัติ + full-text search ในที่เดียว

```java
package com.example.wiki_service.repository;

import com.example.wiki_service.entity.WikiPage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WikiPageRepository extends JpaRepository<WikiPage, Long>, WikiPageSearchRepository {

    List<WikiPage> findBySpaceId(Long spaceId);

    List<WikiPage> findBySpaceIdAndParentIsNull(Long spaceId);

    List<WikiPage> findByParentId(Long parentId);

    Optional<WikiPage> findBySlug(String slug);

    Optional<WikiPage> findByIdAndSpaceId(Long id, Long spaceId);
}
```

---

## PageRevisionRepository.java

```java
package com.example.wiki_service.repository;

import com.example.wiki_service.entity.PageRevision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PageRevisionRepository extends JpaRepository<PageRevision, Long> {

    List<PageRevision> findByPageIdOrderBySavedAtDesc(Long pageId);

    Optional<PageRevision> findFirstByPageIdOrderByVersionDesc(Long pageId);

    Optional<PageRevision> findByIdAndPageId(Long id, Long pageId);
}
```

---

## CommentRepository.java

```java
package com.example.wiki_service.repository;

import com.example.wiki_service.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPageIdOrderByCreatedAtAsc(Long pageId);

    Optional<Comment> findByIdAndPageId(Long id, Long pageId);
}
```

---

## TagRepository.java

```java
package com.example.wiki_service.repository;

import com.example.wiki_service.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByName(String name);
}
```

---

## UploadRepository.java

```java
package com.example.wiki_service.repository;

import com.example.wiki_service.entity.Upload;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UploadRepository extends JpaRepository<Upload, Long> {

    List<Upload> findByUploadedById(Long userId);
}
```

---

## สรุป Repositories

| Repository | Entity | Method พิเศษ |
|---|---|---|
| `UserRepository` | `User` | `existsByEmail`, `findByEmail`, `findByActiveTrue` |
| `SpaceRepository` | `Space` | `findBySlug`, `findByOwnerId`, `existsBySlug` |
| `WikiPageSearchRepository` | `WikiPage` | `searchPages` (interface) |
| `WikiPageSearchRepositoryImpl` | `WikiPage` | Native SQL + PostgreSQL full-text search |
| `WikiPageRepository` | `WikiPage` | `findBySpaceId`, `findBySlug`, `findBySpaceIdAndParentIsNull`, `findByParentId` |
| `PageRevisionRepository` | `PageRevision` | `findByPageIdOrderBySavedAtDesc`, `findFirstByPageIdOrderByVersionDesc` |
| `CommentRepository` | `Comment` | `findByPageIdOrderByCreatedAtAsc` |
| `TagRepository` | `Tag` | `findByName` |
| `UploadRepository` | `Upload` | `findByUploadedById` |

> method ที่ขึ้นต้นด้วย `find...`, `exists...`, `count...` — Spring Data JPA แปลงชื่อ method เป็น SQL ให้อัตโนมัติ ไม่ต้องเขียน query เอง
