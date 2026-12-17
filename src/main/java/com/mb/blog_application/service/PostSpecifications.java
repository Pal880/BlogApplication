package com.mb.blog_application.service;

import com.mb.blog_application.entity.Posts;
import com.mb.blog_application.entity.Tags;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;
public class PostSpecifications {

    public static Specification<Posts> build(String search, List<String> authors,
                                             List<Long> tagIds, LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            query.distinct(true);   // tag joins would otherwise duplicate rows
            List<Predicate> and = new ArrayList<>();

            and.add(cb.isTrue(root.get("published")));   // public users see published only

            // SEARCH: OR across title, content, author, excerpt, tag name
            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase() + "%";
                Join<Posts, Tags> searchTag = root.join("tags", JoinType.LEFT);
                and.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("content")), like),
                        cb.like(cb.lower(root.get("author")), like),
                        cb.like(cb.lower(root.get("excerpt")), like),
                        cb.like(cb.lower(searchTag.get("name")), like)
                ));
            }

            // FILTERS: AND between different filters, OR within one filter
            if (authors != null && !authors.isEmpty()) {
                and.add(root.get("author").in(authors));
            }
            if (tagIds != null && !tagIds.isEmpty()) {
                Join<Posts, Tags> filterTag = root.join("tags", JoinType.INNER); // separate join from search
                and.add(filterTag.get("id").in(tagIds));
            }
            if (from != null) {
                and.add(cb.greaterThanOrEqualTo(root.get("publishedAt"), from.atStartOfDay()));
            }
            if (to != null) {
                and.add(cb.lessThan(root.get("publishedAt"), to.plusDays(1).atStartOfDay()));
            }
            return cb.and(and.toArray(new Predicate[0]));
        };
    }
}
