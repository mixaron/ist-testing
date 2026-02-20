package ru.ryabchuk.blogapi.blog.domain;

public class CommentNotFoundException extends RuntimeException {
    public CommentNotFoundException(Long id) {
        super("Comment not found with id " + id);
    }
}