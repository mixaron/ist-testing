package ru.ryabchuk.blogapi.blog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ryabchuk.blogapi.blog.domain.Blog;
import ru.ryabchuk.blogapi.blog.domain.Comment;
import ru.ryabchuk.blogapi.blog.dto.CommentRequest;
import ru.ryabchuk.blogapi.blog.dto.CommentResponse;
import ru.ryabchuk.blogapi.blog.domain.BlogNotFoundException;
import ru.ryabchuk.blogapi.blog.domain.CommentNotFoundException;
import ru.ryabchuk.blogapi.blog.repository.BlogRepository;
import ru.ryabchuk.blogapi.blog.repository.CommentRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final BlogRepository blogRepository;

        public CommentResponse createComment(Long blogId, CommentRequest request) {

        Blog blog = blogRepository.findById(blogId)
                .orElseThrow(() -> new BlogNotFoundException(blogId));

        Comment comment = Comment.builder()
                .content(request.getContent())
                .authorName(request.getAuthorName())
                .blog(blog)
                .build();

        Comment saved = commentRepository.save(comment);

        return CommentResponse.builder()
                .id(saved.getId())
                .content(saved.getContent())
                .authorName(saved.getAuthorName())
                .build();
    }

    @Transactional(readOnly = true)
    public CommentResponse getCommentById(Long id) {

        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException(id));

        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorName(comment.getAuthorName())
                .build();
    }

    public CommentResponse updateComment(Long id, CommentRequest request) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException(id));

        comment.setContent(request.getContent());

        if (request.getAuthorName() != null) {
            comment.setAuthorName(request.getAuthorName());
        }

        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorName(comment.getAuthorName())
                .build();
    }

    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        commentRepository.delete(comment);
    }
}