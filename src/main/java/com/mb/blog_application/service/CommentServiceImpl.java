package com.mb.blog_application.service;

import com.mb.blog_application.dto.CommentDTO;
import com.mb.blog_application.entity.Comment;
import com.mb.blog_application.entity.Post;
import com.mb.blog_application.exception.ResourceNotFoundException;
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

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public CommentServiceImpl(CommentRepository commentRepository,PostRepository postRepository,UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }


    @Transactional
    public String addComment(CommentDTO dto, Long postId, Long userId) {

        Post post = postRepository.findById(postId).orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
        Comment comment = toEntity(dto);
        comment.setPost(post);
        // logged in: remember who wrote it; anonymous: stays null
        if (userId != null) {
            comment.setUser(userRepository.getReferenceById(userId));
        }
        commentRepository.save(comment);
        return "Comment added successfully";
    }



    public Page<CommentDTO> getComments(Long postId, Pageable pageable) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: ");
        }
        return commentRepository.findByPostId(postId, pageable).map(this::toDTO);
    }


    @Transactional
    public String updateComment(Long commentId, CommentDTO dto) {
        Comment comment = commentRepository.findById(commentId).orElseThrow(() -> new ResourceNotFoundException("Post not found with id: "+commentId));
        comment.setComment(dto.getComment());
        return "Comment updated successfully";
    }

    @Override
    @Transactional
    public String deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId).orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + commentId));
        commentRepository.delete(comment);
        return "Comment deleted successfully";
    }

    private Comment toEntity(CommentDTO dto) {

        Comment comment = new Comment();
        comment.setName(dto.getName());
        comment.setEmail(dto.getEmail());
        comment.setComment(dto.getComment());
        return comment;
    }

    private CommentDTO toDTO(Comment comment) {

        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setName(comment.getName());
        dto.setEmail(comment.getEmail());
        dto.setComment(comment.getComment());
        dto.setUserId(comment.getUser() != null ? comment.getUser().getId() : null);
        dto.setPostId(comment.getPost().getId());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());
        return dto;
    }

}
