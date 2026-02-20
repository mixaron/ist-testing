package ru.ryabchuk.blogapi.blog.domain;

public class BlogNotFoundException extends RuntimeException {
    public BlogNotFoundException(Long id) {
        super("Blog not found with id " + id);
    }
}