package ru.ryabchuk.blogapi.blog.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content")
    private String content;

    @Column(name = "author_name")
    private String authorName;

    @ManyToOne
    @JoinColumn(name = "blog_id")
    private Blog blog;
}
