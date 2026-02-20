package ru.ryabchuk.blogapi.blog.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentRequest {
    private String content;
    private String authorName;
}