package com.mb.blog_application.controller;

import com.mb.blog_application.dto.CommentDTO;
import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.dto.ResponseDTO;
import com.mb.blog_application.entity.Post;
import com.mb.blog_application.security.PostSecurity;
import com.mb.blog_application.security.SecurityUtils;
import com.mb.blog_application.service.CommentService;
import com.mb.blog_application.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PostController {

    @Autowired
    private  PostService postService;
    @Autowired
    private  CommentService commentService;
    @Autowired
    private  PostSecurity postSecurity;


    @GetMapping("/posts")
    public ResponseEntity<ResponseDTO<Map<String, Object>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<String> authorId,
            @RequestParam(required = false) List<Long> tagId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "desc") String order,
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit) {

        Page<PostCreateDTO> page = postService.getPosts(
                search, authorId, tagId, fromDate, toDate, order, start, limit);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("posts", page.getContent());
        data.put("filter", postService.getFilterData());
        addPage(data, page);
        return ResponseEntity.ok(ResponseDTO.ok("Posts fetched", data));
    }

    @GetMapping("/post/{id}")
    public ResponseEntity<ResponseDTO<Map<String, Object>>> view(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {

        PostCreateDTO post = postService.getBlogById(id);
        Page<CommentDTO> comments = commentService.getComments(id, pageable);
        comments.forEach(c -> c.setEmail(null)); // don't expose commenters' emails

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("post", post);
        data.put("comments", comments.getContent());
        addPage(data, comments);
        data.put("loggedIn", SecurityUtils.isLoggedIn());
        data.put("canManage", postSecurity.canModify(id));
        data.put("currentUserId", SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ResponseDTO.ok("Post fetched", data));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/posts")
    public ResponseEntity<ResponseDTO<PostCreateDTO>> create(@RequestBody PostCreateDTO dto) {
        enforceAuthor(dto);
        Post saved = postService.createPost(dto);
        return ResponseEntity.created(URI.create("/api/posts/" + saved.getId()))
                .body(ResponseDTO.ok("Post created", postService.getBlogById(saved.getId())));
    }

    @PreAuthorize("@postSecurity.canModify(#id)")
    @PutMapping("/posts/{id}")
    public ResponseEntity<ResponseDTO<PostCreateDTO>> update(@PathVariable Long id,
                                                             @RequestBody PostCreateDTO dto) {
        enforceAuthor(dto);
        postService.updatePost(dto, id);
        return ResponseEntity.ok(ResponseDTO.ok("Post updated", postService.getBlogById(id)));
    }

    @PreAuthorize("@postSecurity.canModify(#id)")
    @DeleteMapping("/posts/{id}")
    public ResponseEntity<ResponseDTO<Void>> delete(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.ok(ResponseDTO.ok("Post deleted", null));
    }



    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<ResponseDTO<Void>> addComment(@PathVariable Long postId,
                                                        @RequestBody CommentDTO dto) {
        SecurityUtils.getCurrentUser().ifPresent(u -> {
            dto.setName(u.getName());
            dto.setEmail(u.getEmail());
        });
        commentService.addComment(dto, postId, SecurityUtils.getCurrentUserId()); // null if anonymous
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseDTO.ok("Comment added", null));
    }

    @PreAuthorize("@commentSecurity.canModify(#commentId)")
    @PutMapping("/comments/{commentId}")
    public ResponseEntity<ResponseDTO<Void>> updateComment(@PathVariable Long commentId,
                                                           @RequestBody CommentDTO dto) {
        commentService.updateComment(commentId, dto);
        return ResponseEntity.ok(ResponseDTO.ok("Comment updated", null));
    }

    @PreAuthorize("@commentSecurity.canModify(#commentId)")
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ResponseDTO<Void>> deleteComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.ok(ResponseDTO.ok("Comment deleted", null));
    }


    // Only an admin may choose the author; everyone else posts as themselves
    private void enforceAuthor(PostCreateDTO dto) {
        if (!SecurityUtils.isAdmin()) {
            SecurityUtils.getCurrentUser().ifPresent(u -> dto.setAuthor(u.getName()));
        }
    }

    private void addPage(Map<String, Object> data, Page<?> page) {
        data.put("page", page.getNumber());
        data.put("size", page.getSize());
        data.put("totalElements", page.getTotalElements());
        data.put("totalPages", page.getTotalPages());
    }
}