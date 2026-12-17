package com.mb.blog_application.service;

import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.entity.Posts;
import com.mb.blog_application.entity.Tags;
import com.mb.blog_application.repository.PostRepository;
import com.mb.blog_application.repository.TagRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public List<PostCreateDTO> getPosts() {

        List<Posts> posts = postRepository.findAll();
        List<PostCreateDTO> postDTOs = new ArrayList<>();
        if (posts == null || posts.isEmpty()) {
            return postDTOs;
        }
        for (Posts post : posts) {
            if (post == null) {
                continue;
            }
            postDTOs.add(toDTO(post));
        }
        return postDTOs;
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

            List<String> tagNames = new ArrayList<>();

            for (Tags tag : post.getTags()) {
                tagNames.add(tag.getName());
            }

            dto.setTags(tagNames);

            return dto;
        }
}