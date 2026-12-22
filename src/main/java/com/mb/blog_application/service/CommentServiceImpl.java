package com.mb.blog_application.service;

import com.mb.blog_application.dto.CommentDTO;
import com.mb.blog_application.entity.Comments;
import com.mb.blog_application.entity.Post;
import com.mb.blog_application.repository.CommentRepository;
import com.mb.blog_application.repository.PostRepository;
import com.mb.blog_application.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service

public class CommentServiceImpl implements CommentService {

    @Autowired
    private  CommentRepository commentRepository;
    @Autowired
    private  PostRepository postRepository;
    @Autowired
    private  UserRepository userRepository;   // add to the service's dependencies


    @Transactional
    public String addComment(CommentDTO dto, Long postId, Long userId) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Comments comment = toEntity(dto);
        comment.setPost(post);

        // logged in: remember who wrote it; anonymous: stays null
        if (userId != null) {
            comment.setUser(userRepository.getReferenceById(userId));
        }

        commentRepository.save(comment);

        return "Comment added successfully";
    }


    @Transactional(readOnly = true)
    public Page<CommentDTO> getComments(
            Long postId, Pageable pageable) {

        if (!postRepository.existsById(postId)) {
            throw new RuntimeException("Post not found");
        }

        return commentRepository.findByPostId(postId, pageable)
                .map(this::toDTO);
    }


    @Transactional
    public String updateComment(Long commentId, CommentDTO dto) {
        Comments comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setComment(dto.getComment());
        return "Comment updated successfully";
    }

    @Override
    @Transactional
    public String deleteComment(Long commentId) {

        Comments comment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new RuntimeException("Comment not found"));

        commentRepository.delete(comment);

        return "Comment deleted successfully";
    }

    private Comments toEntity(CommentDTO dto) {

        Comments comment = new Comments();

        comment.setName(dto.getName());
        comment.setEmail(dto.getEmail());
        comment.setComment(dto.getComment());

        return comment;
    }

    private CommentDTO toDTO(Comments comment) {

        CommentDTO dto = new CommentDTO();

        dto.setId(comment.getId());
        dto.setName(comment.getName());
        dto.setEmail(comment.getEmail());          // was missing
        dto.setComment(comment.getComment());
        dto.setUserId(comment.getUser() != null ? comment.getUser().getId() : null);
        dto.setPostId(comment.getPost().getId());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());

        return dto;
    }

}
