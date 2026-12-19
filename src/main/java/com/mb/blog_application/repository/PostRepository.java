package com.mb.blog_application.repository;
import com.mb.blog_application.entity.Posts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface PostRepository extends JpaRepository<Posts, Long>{

    @Query("""
        select distinct p from Posts p left join p.tags t
        where p.published = true
          and (:search = '' or lower(p.title)   like :search
                            or lower(p.content) like :search
                            or lower(p.author)  like :search
                            or lower(p.excerpt) like :search
                            or lower(t.name)    like :search)
          and (:noAuthors = true or p.author in :authors)
          and (:noTags = true or exists (select 1 from p.tags ft where ft.id in :tagIds))
          and p.publishedAt >= :from
          and p.publishedAt <  :to
        """)
    Page<Posts> search(@Param("search") String search,
                       @Param("noAuthors") boolean noAuthors, @Param("authors") List<String> authors,
                       @Param("noTags") boolean noTags,       @Param("tagIds") List<Long> tagIds,
                       @Param("from") LocalDateTime from,     @Param("to") LocalDateTime to,
                       Pageable pageable);

    @Query("SELECT DISTINCT p.author FROM Posts p ORDER BY p.author ASC")
    List<String> getAllAuthors();
}
