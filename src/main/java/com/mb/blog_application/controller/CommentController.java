package com.mb.blog_application.controller;


import com.mb.blog_application.dto.CommentDTO;
import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    @Autowired
    private CommentService commentService;


    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<String> addComment(
            @PathVariable Long postId,
            @RequestBody CommentDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(dto, postId));
    }

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<Page<CommentDTO>> getComments(
            @PathVariable Long postId,
            Pageable pageable) {

        return ResponseEntity.ok(
                commentService.getComments(postId, pageable));
    }

    @PutMapping("/comments/{commentId}")
    public ResponseEntity<String> updateComment(
            @PathVariable Long commentId,
             @RequestBody CommentDTO dto) {

        return ResponseEntity.ok(
                commentService.updateComment(commentId, dto));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<String> deleteComment(
            @PathVariable Long commentId) {

        return ResponseEntity.ok(
                commentService.deleteComment(commentId));
    }
}
