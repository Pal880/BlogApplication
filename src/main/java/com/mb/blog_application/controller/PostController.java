package com.mb.blog_application.controller;

import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.entity.Posts;
import com.mb.blog_application.service.PostService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @GetMapping("/getAllPost")
    public ResponseEntity< List<PostCreateDTO> > getAllBlog() {

        List<PostCreateDTO> post = postService.getPosts();
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    @GetMapping("/getAllPost/{id}")
    public ResponseEntity<PostCreateDTO> getBlogById(@PathVariable Long id) {

        PostCreateDTO post = postService.getBlogById(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    // Create a new post
    @PostMapping("/addPost")
    public ResponseEntity<Posts> createPost( @RequestBody PostCreateDTO dto) {

        Posts post = postService.createPost(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    @PutMapping("/updatePost/{id}")
    public ResponseEntity<String> updatePost( @PathVariable int id, @RequestBody PostCreateDTO dto) {
        String data = postService.updatePost(dto, id);
        return ResponseEntity.ok(data);
    }

    @DeleteMapping("/deletePost/{id}")
    public ResponseEntity<String> deletePost( @PathVariable Long id) {
         postService.deletePost(id);
        return ResponseEntity.ok("Deleted Successfully");
    }



}