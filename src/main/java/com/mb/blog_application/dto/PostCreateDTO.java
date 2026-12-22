package com.mb.blog_application.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class PostCreateDTO {
    private Long ownerId;
    private  Long id;
    private String title;
    private String excerpt;
    private String content;
    private String author;
    private boolean published = true;
    private LocalDateTime publishedAt;
    private List<String> tags;
}
