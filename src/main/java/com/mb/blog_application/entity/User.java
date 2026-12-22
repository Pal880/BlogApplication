package com.mb.blog_application.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")          // "user" is a reserved word in PostgreSQL
@Getter
@Setter
public class User extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;       // this will be the login username

    @Column(nullable = false)
    private String password;    // always stored BCrypt-hashed, never plain text

    @Enumerated(EnumType.STRING) // stores "ADMIN"/"AUTHOR", not 0/1
    @Column(nullable = false)
    private Role role = Role.AUTHOR;
}