package com.mb.blog_application.service;

import com.mb.blog_application.entity.Post;
import com.mb.blog_application.repository.UserRepository;
import com.mb.blog_application.security.CustomUserDetails;
import com.mb.blog_application.security.SecurityUtils;
import org.springframework.security.access.AccessDeniedException;
import com.mb.blog_application.dto.FilterDTO;
import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.dto.TagDTO;
import com.mb.blog_application.entity.Post;
import com.mb.blog_application.entity.Tags;
import com.mb.blog_application.repository.PostRepository;
import com.mb.blog_application.repository.TagRepository;
import com.mb.blog_application.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PostServiceImpl implements PostService {

    @Autowired
    private PostRepository postRepository;
    @Autowired
    private TagRepository tagRepository;
    @Autowired
    private UserRepository userRepository;

    public PostCreateDTO getBlogById(Long id) {

        Post post = postRepository.findById(id).orElseThrow(() -> new RuntimeException("Post not found with id: " + id));
        return toDTO(post);
    }


    public Page<PostCreateDTO> getPosts(String search, List<String> authors, List<Long> tagIds,
                                        LocalDate from, LocalDate to,
                                        String order, int start, int limit) {

        limit = Math.min(Math.max(limit, 1), 10);                 // max 10 per page (1- 10)
        int page = Math.max(start - 1, 0) / limit;                // start 1, 11, 21 -> page 0, 1, 2

        Sort sort = "asc".equalsIgnoreCase(order)
                ? Sort.by("publishedAt").ascending().and(Sort.by("id"))
                : Sort.by("publishedAt").descending().and(Sort.by("id"));
        Pageable pageable = PageRequest.of(page, limit, sort);

        boolean noAuthors = authors == null || authors.isEmpty();
        boolean noTags = tagIds == null || tagIds.isEmpty();

        return postRepository.search(
                search == null || search.isBlank() ? "" : "%" + search.trim().toLowerCase() + "%",
                noAuthors, noAuthors ? List.of("") : authors,
                noTags, noTags ? List.of(-1L) : tagIds,
                from == null ? LocalDateTime.of(1970, 1, 1, 0, 0) : from.atStartOfDay(),
                to == null ? LocalDateTime.of(3000, 1, 1, 0, 0) : to.plusDays(1).atStartOfDay(),
                pageable
        ).map(this::toDTO);
    }
    @Transactional
    public Post createPost(PostCreateDTO dto) {

        CustomUserDetails current = SecurityUtils.getCurrentUser()
                .orElseThrow(() -> new AccessDeniedException("Login required"));

        Post post = new Post();
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setAuthor(resolveAuthorForCreate(dto, current));            // changed
        post.setOwner(userRepository.getReferenceById(current.getId())); // new
        post.setPublished(dto.isPublished());
        post.setPublishedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        post.setExcerpt(generateExcerpt(dto.getContent()));
        post.setTags(getOrCreateTags(dto.getTags()));

        return postRepository.save(post);
    }

    private String resolveAuthorForCreate(PostCreateDTO dto, CustomUserDetails current) {
        if (SecurityUtils.isAdmin() && dto.getAuthor() != null && !dto.getAuthor().isBlank()) {
            return dto.getAuthor().trim();      // admin may use any author name
        }
        return current.getName();               // authors always post under their own name
    }

    @Transactional
    public String updatePost(PostCreateDTO dto, Long id) {

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (dto != null) {
            post.setTitle(dto.getTitle());
            post.setContent(dto.getContent());
            post.setPublished(dto.isPublished());
            post.setExcerpt(generateExcerpt(dto.getContent()));
            post.setUpdatedAt(LocalDateTime.now());

            // only admin may change the author name; for authors it stays unchanged
            if (SecurityUtils.isAdmin() && dto.getAuthor() != null && !dto.getAuthor().isBlank()) {
                post.setAuthor(dto.getAuthor().trim());
            }

            post.setTags(getOrCreateTags(dto.getTags()));
        }

        postRepository.save(post);
        return "Post updated successfully";
    }

    public void deletePost(Long id) {
        Post post = postRepository.findById(id).orElseThrow(() -> new RuntimeException("Post not found"));
        postRepository.delete(post);
    }

    // Find existing tags or create new ones
    private Set<Tags> getOrCreateTags(List<String> tagNames) {
        Set<Tags> tags = new LinkedHashSet<>();
        if (tagNames == null) {
            return tags;
        }
        for (String tagName : tagNames) {
            if (tagName == null || tagName.isBlank()) {
                continue;
            }
            tagName = tagName.trim();
            Tags tag = tagRepository.findByNameIgnoreCase(tagName).orElse(null);
            if (tag == null) {
                tag = new Tags();
                tag.setName(tagName);
                tag = tagRepository.save(tag);
            }
            tags.add(tag);
        }
        return tags;
    }


    // Generate excerpt using the first 100 words
    private String generateExcerpt(String content) {
        if (content == null || content.isBlank()) {
            return "";
        }
        String[] words = content.trim().split("\\s+");
        if (words.length <= 100) {
            return content.trim();
        }
        StringBuilder excerpt = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            excerpt.append(words[i]).append(" ");
        }
        return excerpt.toString().trim() + "...";
    }


    public PostCreateDTO toDTO(Post post) {

        PostCreateDTO dto = new PostCreateDTO();

        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setExcerpt(post.getExcerpt());
        dto.setAuthor(post.getAuthor());
        dto.setPublished(post.isPublished());
        dto.setPublishedAt(post.getPublishedAt());
        List<String> tagNames = new ArrayList<>();
        dto.setOwnerId(post.getOwner() == null ? null : post.getOwner().getId());

        for (Tags tag : post.getTags()) {
            tagNames.add(tag.getName());
        }

        dto.setTags(tagNames);

        return dto;
    }

    public FilterDTO getFilterData() {
        FilterDTO filterDTO = new FilterDTO();
        List<TagDTO> tags = tagRepository.getAllTags();
        List<String> authors = postRepository.getAllAuthors();
        filterDTO.setAuthors(authors);
        filterDTO.setTags(tags);
        return filterDTO;

    }
}