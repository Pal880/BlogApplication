package com.mb.blog_application.controller;

import com.mb.blog_application.dto.CommentDTO;
import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.entity.Posts;
import com.mb.blog_application.service.CommentService;
import com.mb.blog_application.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class PostViewController {

    private final PostService postService;
    private final CommentService commentService;

    @GetMapping("/")
    public String list(@RequestParam(required = false) String search, @RequestParam(required = false) List<String> authorId, @RequestParam(required = false) List<Long> tagId,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                       @RequestParam(defaultValue = "publishedAt") String sortField,
                       @RequestParam(defaultValue = "desc") String order,
                       @RequestParam(defaultValue = "1") int start,
                       @RequestParam(defaultValue = "10") int limit,
                       Model model) {

        // Only publishedAt sorting is allowed
        sortField = "publishedAt";

        // Fetch filtered and paginated posts
        Page<PostCreateDTO> page = postService.getPosts(search, authorId, tagId, fromDate, toDate, order, start, limit);
        // Preserve filters and sorting during pagination
        UriComponentsBuilder qs = UriComponentsBuilder.newInstance();
        if (search != null && !search.isBlank()) {
            qs.queryParam("search", search.trim());
        }
        if (authorId != null) {
            qs.queryParam("authorId", authorId);
        }
        if (tagId != null) {
            qs.queryParam("tagId", tagId);
        }
        if (fromDate != null) {
            qs.queryParam("fromDate", fromDate);
        }
        if (toDate != null) {
            qs.queryParam("toDate", toDate);
        }
        qs.queryParam("sortField", sortField).queryParam("order", order).queryParam("limit", page.getSize());
        model.addAttribute("page", page);
        model.addAttribute("posts", page.getContent());
        model.addAttribute("limit", page.getSize());
        model.addAttribute("baseQuery", qs.build().encode().toUriString());
        model.addAttribute("filter", postService.getFilterData());
        model.addAttribute("search", search);
        model.addAttribute("selAuthors", authorId == null ? List.<String>of() : authorId);
        model.addAttribute("selTags", tagId == null ? List.<Long>of() : tagId);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("sortField", sortField);
        model.addAttribute("order", order);
        // Matches index.html
        return "index";
    }
    @GetMapping("/posts/{id}")
    public String view(@PathVariable Long id,@PageableDefault(size = 10, sort = "id") Pageable pageable,Model model) {
        model.addAttribute("post", postService.getBlogById(id));
        model.addAttribute("comments", commentService.getComments(id, pageable));
        model.addAttribute("newComment", new CommentDTO());
        return "post";
    }

    @GetMapping("/posts/new")
    public String newForm(Model model) {
        model.addAttribute("post", new PostCreateDTO());
        return "post-form";
    }

    @PostMapping("/posts")
    public String create(@ModelAttribute PostCreateDTO dto) {
        Posts saved = postService.createPost(dto);
        return "redirect:/posts/" + saved.getId();
    }

    @GetMapping("/posts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.getBlogById(id));
        return "post-form";
    }


    @PostMapping("/posts/{id}/update")
    public String update(@PathVariable int id, @ModelAttribute PostCreateDTO dto) {
        postService.updatePost(dto, id);
        return "redirect:/posts/" + id;
    }


    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id) {
        postService.deletePost(id);
        return "redirect:/";
    }


    @PostMapping("/posts/{postId}/comments")
    public String addComment(@PathVariable Long postId, @ModelAttribute CommentDTO dto) {
        commentService.addComment(dto, postId);
        return "redirect:/posts/" + postId;
    }

    @PostMapping("/comments/{commentId}/update")
    public String updateComment(@PathVariable Long commentId, @RequestParam Long postId, @ModelAttribute CommentDTO dto) {
        commentService.updateComment(commentId, dto);
        return "redirect:/posts/" + postId;
    }

    @PostMapping("/comments/{commentId}/delete")
    public String deleteComment(@PathVariable Long commentId, @RequestParam Long postId) {
        commentService.deleteComment(commentId);
        return "redirect:/posts/" + postId;
    }

}