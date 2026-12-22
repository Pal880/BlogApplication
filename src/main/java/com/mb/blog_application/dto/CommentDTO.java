package com.mb.blog_application.dto;

import lombok.Getter;
import lombok.Setter;

import java.security.PrivateKey;
import java.time.LocalDateTime;

@Getter
@Setter
public class CommentDTO {

    private Long   id;
    private String name;
    private String email;
    private String comment;
    private Long postId;
    private  Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime  updatedAt;
}