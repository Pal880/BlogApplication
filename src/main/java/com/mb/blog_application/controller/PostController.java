package com.mb.blog_application.controller;

import com.mb.blog_application.dto.FilterDTO;
import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.entity.Posts;
import com.mb.blog_application.service.PostService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @GetMapping("/getAllfilter")
    public ResponseEntity<FilterDTO> getAllFilterData() {
        return ResponseEntity.ok(postService.getFilterData());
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

    @GetMapping("/getAllPostss")
    public ResponseEntity<Page<PostCreateDTO>> getAllBlog(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<String> author,
            @RequestParam(required = false) List<Long> tagId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "desc") String order,
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit) {

        Page<PostCreateDTO> posts = postService.getPostss(search, author, tagId, fromDate, toDate, order, start, limit);
        return ResponseEntity.ok(posts);
    }

}