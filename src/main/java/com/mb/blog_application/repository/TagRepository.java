package com.mb.blog_application.repository;

import com.mb.blog_application.dto.TagDTO;
import com.mb.blog_application.entity.Tags;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tags,Long> {

    Optional<Tags> findByNameIgnoreCase(String name);

    @Query("SELECT new com.mb.blog_application.dto.TagDTO(t.id, t.name) FROM Tags t ORDER BY t.name ASC ")
    List<TagDTO> getAllTags();
}
