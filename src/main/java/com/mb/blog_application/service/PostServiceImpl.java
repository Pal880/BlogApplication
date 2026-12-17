package com.mb.blog_application.service;

import com.mb.blog_application.dto.FilterDTO;
import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.dto.TagDTO;
import com.mb.blog_application.entity.Posts;
import com.mb.blog_application.entity.Tags;
import com.mb.blog_application.repository.PostRepository;
import com.mb.blog_application.repository.TagRepository;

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
@RequiredArgsConstructor
public class PostServiceImpl implements PostService{

    @Autowired
    private PostRepository postRepository;
    @Autowired
    private  TagRepository tagRepository;

    public PostCreateDTO getBlogById(Long id) {

        Posts post = postRepository.findById(id).orElseThrow(() -> new RuntimeException("Post not found with id: " + id));
        return toDTO(post);
    }


    public Page<PostCreateDTO> getPostss(String search, List<String> authors, List<Long> tagIds,
                                        LocalDate from, LocalDate to,
                                        String order, int start, int limit) {

        limit = Math.min(Math.max(limit, 1), 10);                 // max 10 per page
        int page = Math.max(start - 1, 0) / limit;                // start 1, 11, 21 -> page 0, 1, 2

        Sort sort = "asc".equalsIgnoreCase(order)
                ? Sort.by("publishedAt").ascending().and(Sort.by("id"))
                : Sort.by("publishedAt").descending().and(Sort.by("id"));
        Pageable pageable = PageRequest.of(page, limit, sort);

        boolean noAuthors = authors == null || authors.isEmpty();
        boolean noTags    = tagIds == null || tagIds.isEmpty();

        return postRepository.search(
                search == null || search.isBlank() ? "" : "%" + search.trim().toLowerCase() + "%",
                noAuthors, noAuthors ? List.of("") : authors,      // dummy list: an empty IN () list can fail
                noTags,    noTags    ? List.of(-1L) : tagIds,
                from == null ? LocalDateTime.of(1970, 1, 1, 0, 0) : from.atStartOfDay(),
                to   == null ? LocalDateTime.of(3000, 1, 1, 0, 0) : to.plusDays(1).atStartOfDay(),
                pageable
        ).map(this::toDTO);
    }

    @Transactional
    public Posts createPost(PostCreateDTO dto) {

        // Create and set post details
        Posts post = new Posts();

        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setAuthor(dto.getAuthor());
        post.setPublished(dto.isPublished());
        post.setPublishedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());

        // Generate excerpt
        post.setExcerpt(generateExcerpt(dto.getContent()));

        // Get existing tags or create new tags
        Set<Tags> tags = getOrCreateTags(dto.getTags());

        // Assign tags to post
        post.setTags(tags);

        // Save post along with its tag relationships
        return postRepository.save(post);
    }

        @Transactional
        public String updatePost(PostCreateDTO dto, int id) {

            Posts post = postRepository.findById((long) id)
                    .orElseThrow(() -> new RuntimeException("Post not found"));

            // Update post details
            if (dto != null) {
                post.setTitle(dto.getTitle());
                post.setContent(dto.getContent());
                post.setAuthor(dto.getAuthor());
                post.setPublished(dto.isPublished());
                post.setExcerpt(generateExcerpt(dto.getContent()));
                post.setUpdatedAt(LocalDateTime.now());
            }
            // Update tags
            Set<Tags> tags = getOrCreateTags(dto.getTags());
            post.setTags(tags);
            // Save updated post
            postRepository.save(post);
            return "Post updated successfully";
        }

    public void deletePost(Long id) {
        Posts post = postRepository.findById(id).orElseThrow(() -> new RuntimeException("Post not found"));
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



        public PostCreateDTO toDTO(Posts post) {

            PostCreateDTO dto = new PostCreateDTO();

            dto.setId(post.getId());
            dto.setTitle(post.getTitle());
            dto.setContent(post.getContent());
            dto.setExcerpt(post.getExcerpt());
            dto.setAuthor(post.getAuthor());
            dto.setPublished(post.isPublished());
            dto.setPublishedAt(post.getPublishedAt());
            List<String> tagNames = new ArrayList<>();

            for (Tags tag : post.getTags()) {
                tagNames.add(tag.getName());
            }

            dto.setTags(tagNames);

            return dto;
        }

    public FilterDTO getFilterData() {
        FilterDTO filterDTO = new FilterDTO();
        List<TagDTO>  tags =    tagRepository.getAllTags();
        List<String> authors =  postRepository.getAllAuthors();
        filterDTO.setAuthors(authors);
        filterDTO.setTags(tags);
        return filterDTO;

    }
}