package com.mb.blog_application.controller;

import com.mb.blog_application.dto.CommentDTO;
import com.mb.blog_application.dto.PostCreateDTO;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

@Controller
public class PostViewController {

    @Autowired
    private  PostService postService;
    @Autowired
    private  CommentService commentService;
    @Autowired
    private  PostSecurity postSecurity;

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
    public String view(@PathVariable Long id, @PageableDefault(size = 10, sort = "id") Pageable pageable, Model model) {
        CommentDTO newComment = new CommentDTO();
        SecurityUtils.getCurrentUser().ifPresent(u -> {
            newComment.setName(u.getName());
            newComment.setEmail(u.getEmail());
        });
        model.addAttribute("post", postService.getBlogById(id));
        model.addAttribute("comments", commentService.getComments(id, pageable));
        model.addAttribute("newComment", newComment);
        model.addAttribute("loggedIn", SecurityUtils.isLoggedIn());
        model.addAttribute("canManage", postSecurity.canModify(id));
        model.addAttribute("currentUserId", SecurityUtils.getCurrentUserId());
        model.addAttribute("isAdmin", SecurityUtils.isAdmin());
        return "post";
    }

    @GetMapping("/posts/new")
    public String newForm(Model model) {
        PostCreateDTO dto = new PostCreateDTO();
        SecurityUtils.getCurrentUser().ifPresent(u -> dto.setAuthor(u.getName())); // prefill
        model.addAttribute("post", dto);
        model.addAttribute("isAdmin", SecurityUtils.isAdmin());
        return "post-form";
    }


    @PreAuthorize("@postSecurity.canModify(#id)")
    @GetMapping("/posts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.getBlogById(id));
        model.addAttribute("isAdmin", SecurityUtils.isAdmin());
        return "post-form";
    }

    @PostMapping("/posts")
    public String create(@ModelAttribute PostCreateDTO dto) {
        Post saved = postService.createPost(dto);
        return "redirect:/posts/" + saved.getId();
    }

    @PreAuthorize("@postSecurity.canModify(#id)")
    @PostMapping("/posts/{id}/update")
    public String update(@PathVariable Long id, @ModelAttribute PostCreateDTO dto) {
        postService.updatePost(dto, id);
        return "redirect:/posts/" + id;
    }



    @PreAuthorize("@postSecurity.canModify(#id)")
    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id) {
        postService.deletePost(id);
        return "redirect:/";
    }




    @PostMapping("/posts/{postId}/comments")
    public String addComment(@PathVariable Long postId, @ModelAttribute CommentDTO dto) {
        SecurityUtils.getCurrentUser().ifPresent(u -> {
            dto.setName(u.getName());
            dto.setEmail(u.getEmail());
        });
        commentService.addComment(dto, postId, SecurityUtils.getCurrentUserId()); // null if anonymous
        return "redirect:/posts/" + postId;
    }

    @PreAuthorize("@commentSecurity.canModify(#commentId)")
    @PostMapping("/comments/{commentId}/update")
    public String updateComment(@PathVariable Long commentId, @RequestParam Long postId,
                                @ModelAttribute CommentDTO dto) {
        commentService.updateComment(commentId, dto);
        return "redirect:/posts/" + postId;
    }

    @PreAuthorize("@commentSecurity.canModify(#commentId)")
    @PostMapping("/comments/{commentId}/delete")
    public String deleteComment(@PathVariable Long commentId, @RequestParam Long postId) {
        commentService.deleteComment(commentId);
        return "redirect:/posts/" + postId;
    }

}