package com.mb.blog_application.repository;

import com.mb.blog_application.entity.Tags;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TagRepository extends JpaRepository<Tags,Long> {

    Optional<Tags> findByNameIgnoreCase(String name);
}
