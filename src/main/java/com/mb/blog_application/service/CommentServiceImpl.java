package com.mb.blog_application.service;

import com.mb.blog_application.dto.CommentDTO;
import com.mb.blog_application.entity.Comments;
import com.mb.blog_application.entity.Posts;
import com.mb.blog_application.repository.CommentRepository;
import com.mb.blog_application.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    @Autowired
    private  CommentRepository commentRepository;
    @Autowired
    private  PostRepository postRepository;

    @Override
    @Transactional
    public String addComment(CommentDTO dto, Long postId) {

        Posts post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));

        Comments comment = toEntity(dto);
        comment.setPost(post);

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
                .orElseThrow(() ->
                        new RuntimeException("Comment not found"));
        dto.setId(comment.getId());
        comment.setName(dto.getName());
        comment.setEmail(dto.getEmail());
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
        dto.setComment(comment.getComment());
        dto.setPostId(comment.getPost().getId());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());

        return dto;
    }

}
